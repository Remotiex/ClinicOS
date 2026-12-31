package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.PatientAccountRepositoryEx;
import com.remotiex.clinicos.repository.ex.PatientProfileRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.PatientAccountRowDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientAccountRowDtoEx.ProfileRowDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientRecordDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientRecordDtoEx.VisitDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.PhoneUtilEx;
import com.remotiex.clinicos.web.rest.ex.vm.CreatePatientVM;
import com.remotiex.clinicos.web.rest.ex.vm.UpdatePatientProfileVM;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Patients: the ACCOUNT is the phone, the PROFILES are the people on it (FR-41 family profiles).
 * Identity is per clinic — never joined across clinics.
 */
@Service
@Transactional
public class PatientServiceEx {

    private static final int MAX_SEARCH_RESULTS = 25;

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final PatientAccountRepositoryEx patientAccountRepositoryEx;
    private final PatientProfileRepositoryEx patientProfileRepositoryEx;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final AuditLogRecorderEx audit;

    public PatientServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        PatientAccountRepositoryEx patientAccountRepositoryEx,
        PatientProfileRepositoryEx patientProfileRepositoryEx,
        BookingRepositoryEx bookingRepositoryEx,
        AuditLogRecorderEx audit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.patientAccountRepositoryEx = patientAccountRepositoryEx;
        this.patientProfileRepositoryEx = patientProfileRepositoryEx;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.audit = audit;
    }

    /**
     * S-05 search: matches an account's OWN phone, or any profile on it by name — a hit surfaces the
     * WHOLE family (not just the matching profile), same as the exact-phone lookup does. Each profile
     * carries the no-show badge counts (FR-26), computed in 3 grouped aggregates for the whole page.
     */
    @Transactional(readOnly = true)
    public List<PatientAccountRowDtoEx> search(Long clinicId, String q, Integer limit) {
        tenant.requireMember(clinicId);
        if (q == null || q.isBlank()) {
            return List.of();
        }
        int size = Math.min(limit != null && limit > 0 ? limit : MAX_SEARCH_RESULTS, MAX_SEARCH_RESULTS);
        List<PatientAccount> accounts = patientAccountRepositoryEx.searchInClinic(clinicId, q.trim(), PageRequest.of(0, size));
        return toAccountRows(clinicId, accounts);
    }

    /** Browse every account (family) in the clinic, paginated — for a list screen with no query typed yet. */
    @Transactional(readOnly = true)
    public Page<PatientAccountRowDtoEx> list(Long clinicId, Pageable pageable) {
        tenant.requireMember(clinicId);
        Page<PatientAccount> page = patientAccountRepositoryEx.findByClinic_Id(clinicId, pageable);
        return new PageImpl<>(toAccountRows(clinicId, page.getContent()), pageable, page.getTotalElements());
    }

    /** Groups every profile under its account and enriches each with visit counts, batched for the whole page. */
    private List<PatientAccountRowDtoEx> toAccountRows(Long clinicId, List<PatientAccount> accounts) {
        if (accounts.isEmpty()) {
            return List.of();
        }

        List<Long> accountIds = accounts.stream().map(PatientAccount::getId).toList();
        List<PatientProfile> profiles = patientProfileRepositoryEx.findByAccount_IdIn(accountIds);
        Map<Long, List<PatientProfile>> profilesByAccount = profiles
            .stream()
            .sorted(Comparator.comparing(PatientProfile::getId))
            .collect(Collectors.groupingBy(p -> p.getAccount().getId()));

        List<Long> profileIds = profiles.stream().map(PatientProfile::getId).toList();
        Map<Long, Long> completed = countsByProfile(clinicId, profileIds, BookingState.DONE);
        Map<Long, Long> noShows = countsByProfile(clinicId, profileIds, BookingState.NO_SHOW);
        Map<Long, Long> totals = totalsByProfile(clinicId, profileIds);
        Map<Long, LocalDate> lastVisits = lastVisitsByProfile(clinicId, profileIds);

        return accounts
            .stream()
            .map(a ->
                new PatientAccountRowDtoEx(
                    a.getId(),
                    a.getPhone(),
                    a.getIsBlocked(),
                    profilesByAccount
                        .getOrDefault(a.getId(), List.of())
                        .stream()
                        .map(p ->
                            new ProfileRowDtoEx(
                                p.getId(),
                                p.getFullName(),
                                p.getBirthYear(),
                                p.getGender(),
                                p.getFileNumber(),
                                completed.getOrDefault(p.getId(), 0L),
                                noShows.getOrDefault(p.getId(), 0L),
                                totals.getOrDefault(p.getId(), 0L),
                                lastVisits.get(p.getId())
                            )
                        )
                        .toList()
                )
            )
            .toList();
    }

    /** The thin patient record (FR-40): identity + visit history + no-show counts. Per PROFILE. */
    @Transactional(readOnly = true)
    public PatientRecordDtoEx getRecord(Long clinicId, Long profileId) {
        tenant.requireMember(clinicId);
        PatientProfile profile = patientProfileRepositoryEx
            .findOneByIdAndClinic_Id(profileId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient profile not found"));
        PatientAccount account = profile.getAccount();

        List<VisitDtoEx> visits = bookingRepositoryEx
            .findByClinic_IdAndProfile_IdOrderByIdDesc(clinicId, profileId)
            .stream()
            .map(PatientServiceEx::toVisit)
            .toList();

        return new PatientRecordDtoEx(
            profile.getId(),
            profile.getFullName(),
            profile.getBirthYear(),
            profile.getGender(),
            profile.getFileNumber(),
            account != null ? account.getId() : null,
            account != null ? account.getPhone() : null,
            account != null ? account.getIsBlocked() : null,
            account != null ? account.getBlockReason() : null,
            bookingRepositoryEx.countByClinic_IdAndProfile_IdAndState(clinicId, profileId, BookingState.DONE),
            bookingRepositoryEx.countByClinic_IdAndProfile_IdAndState(clinicId, profileId, BookingState.NO_SHOW),
            bookingRepositoryEx.countByClinic_IdAndProfile_Id(clinicId, profileId),
            bookingRepositoryEx.lastVisitDate(clinicId, profileId, BookingState.DONE),
            visits
        );
    }

    /**
     * Edit a profile's own fields (name/birth year/gender/file number). Does not move it to a
     * different account/phone — that would mean merging families, a separate, unbuilt operation.
     */
    public PatientRecordDtoEx updateProfile(Long clinicId, Long profileId, UpdatePatientProfileVM vm) {
        tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.RECEPTIONIST);
        PatientProfile profile = patientProfileRepositoryEx
            .findOneByIdAndClinic_Id(profileId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient profile not found"));

        profile.setFullName(vm.getFullName());
        profile.setBirthYear(vm.getBirthYear());
        profile.setGender(vm.getGender());
        profile.setFileNumber(vm.getFileNumber());
        patientProfileRepositoryEx.save(profile);

        return getRecord(clinicId, profileId);
    }

    /**
     * FR-39: stop a phone number, and so everyone on it, from booking in this clinic. Bookings already made
     * are left alone.
     */
    public void block(Long clinicId, Long accountId, String reason) {
        setBlocked(clinicId, accountId, reason);
    }

    public void unblock(Long clinicId, Long accountId) {
        setBlocked(clinicId, accountId, null);
    }

    /** @param reason why it is blocked, or null to unblock */
    private void setBlocked(Long clinicId, Long accountId, String reason) {
        ClinicMember actor = tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.RECEPTIONIST);
        PatientAccount account = patientAccountRepositoryEx
            .findOneByIdAndClinic_Id(accountId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        String before = describeBlock(account);
        account.setIsBlocked(reason != null);
        account.setBlockReason(reason);
        patientAccountRepositoryEx.save(account);
        audit.record(
            account.getClinic(),
            actor.getUserProfile(),
            "PatientAccount",
            accountId,
            reason != null ? "BLOCK" : "UNBLOCK",
            before,
            describeBlock(account)
        );
    }

    private static String describeBlock(PatientAccount account) {
        return Boolean.TRUE.equals(account.getIsBlocked()) ? "blocked; reason=" + account.getBlockReason() : "not blocked";
    }

    private Map<Long, Long> countsByProfile(Long clinicId, List<Long> ids, BookingState state) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return bookingRepositoryEx
            .countByProfileAndState(clinicId, ids, state)
            .stream()
            .collect(
                Collectors.toMap(BookingRepositoryEx.ProfileStateCount::getProfileId, BookingRepositoryEx.ProfileStateCount::getTotal)
            );
    }

    private Map<Long, Long> totalsByProfile(Long clinicId, List<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return bookingRepositoryEx
            .countByProfile(clinicId, ids)
            .stream()
            .collect(
                Collectors.toMap(BookingRepositoryEx.ProfileStateCount::getProfileId, BookingRepositoryEx.ProfileStateCount::getTotal)
            );
    }

    private Map<Long, LocalDate> lastVisitsByProfile(Long clinicId, List<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return bookingRepositoryEx
            .lastVisitByProfile(clinicId, ids, BookingState.DONE)
            .stream()
            .filter(r -> r.getLastVisit() != null)
            .collect(
                Collectors.toMap(BookingRepositoryEx.ProfileLastVisit::getProfileId, BookingRepositoryEx.ProfileLastVisit::getLastVisit)
            );
    }

    private static VisitDtoEx toVisit(Booking b) {
        ShiftInstance si = b.getShiftInstance();
        ClinicMember doc = si != null ? si.getDoctorMember() : null;
        UserProfile docProfile = doc != null ? doc.getUserProfile() : null;
        ServiceItem visitType = b.getVisitTypeService();
        return new VisitDtoEx(
            b.getId(),
            si != null ? si.getDate() : null,
            docProfile != null ? docProfile.getFullName() : null,
            visitType != null ? visitType.getNameAr() : null,
            visitType != null ? visitType.getId() : null,
            b.getState(),
            b.getQueueNumber()
        );
    }

    /** Desk step 1: type the phone → existing patient + their family profiles, or empty (⇒ quick-create). */
    @Transactional(readOnly = true)
    public Optional<PatientDtoEx> lookupByPhone(Long clinicId, String rawPhone) {
        tenant.requireMember(clinicId);
        String phone = PhoneUtilEx.normalizeEgyptianMobile(rawPhone);
        return patientAccountRepositoryEx
            .findOneByClinic_IdAndPhone(clinicId, phone)
            .map(account -> OpsMapperEx.from(account, patientProfileRepositoryEx.findByAccount_IdOrderByIdAsc(account.getId())));
    }

    /**
     * Quick-create a profile. The account (phone) is found-or-created; posting again with the same
     * phone and a different name simply adds another family member to it.
     */
    public PatientDtoEx createProfile(Long clinicId, CreatePatientVM vm) {
        tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.RECEPTIONIST);

        // Offline idempotency: replaying the same clientId must not create a second profile.
        if (vm.getClientId() != null) {
            Optional<PatientProfile> existing = patientProfileRepositoryEx.findOneByClientId(vm.getClientId());
            if (existing.isPresent()) {
                PatientAccount account = existing.orElseThrow().getAccount();
                return OpsMapperEx.from(account, patientProfileRepositoryEx.findByAccount_IdOrderByIdAsc(account.getId()));
            }
        }

        String phone = PhoneUtilEx.normalizeEgyptianMobile(vm.getPhone());
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        PatientAccount account = patientAccountRepositoryEx.findOneByClinic_IdAndPhone(clinicId, phone).orElseGet(() -> {
            PatientAccount created = new PatientAccount().clinic(clinic).phone(phone).isBlocked(false);
            patientAccountRepositoryEx.save(created);
            return created;
        });

        PatientProfile profile = new PatientProfile()
            .clinic(clinic)
            .account(account)
            .fullName(vm.getFullName())
            .birthYear(vm.getBirthYear())
            .gender(vm.getGender())
            .fileNumber(vm.getFileNumber())
            .clientId(vm.getClientId());
        patientProfileRepositoryEx.save(profile);

        return OpsMapperEx.from(account, patientProfileRepositoryEx.findByAccount_IdOrderByIdAsc(account.getId()));
    }
}
