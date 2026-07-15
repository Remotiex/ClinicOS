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
import com.remotiex.clinicos.repository.search.PatientAccountSearchRepository;
import com.remotiex.clinicos.repository.search.PatientProfileSearchRepository;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientRecordDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientRecordDtoEx.VisitDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientSearchRowDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.PhoneUtilEx;
import com.remotiex.clinicos.web.rest.ex.vm.CreatePatientVM;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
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
    private final PatientAccountSearchRepository patientAccountSearchRepository;
    private final PatientProfileSearchRepository patientProfileSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public PatientServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        PatientAccountRepositoryEx patientAccountRepositoryEx,
        PatientProfileRepositoryEx patientProfileRepositoryEx,
        BookingRepositoryEx bookingRepositoryEx,
        PatientAccountSearchRepository patientAccountSearchRepository,
        PatientProfileSearchRepository patientProfileSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.patientAccountRepositoryEx = patientAccountRepositoryEx;
        this.patientProfileRepositoryEx = patientProfileRepositoryEx;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.patientAccountSearchRepository = patientAccountSearchRepository;
        this.patientProfileSearchRepository = patientProfileSearchRepository;
        this.afterCommit = afterCommit;
    }

    /**
     * S-05 search by NAME or phone, clinic-scoped. Each row carries the no-show badge counts (FR-26)
     * so the list renders without an extra call per row (counts come from 3 grouped aggregates).
     */
    @Transactional(readOnly = true)
    public List<PatientSearchRowDtoEx> search(Long clinicId, String q, Integer limit) {
        tenant.requireMember(clinicId);
        if (q == null || q.isBlank()) {
            return List.of();
        }
        int size = Math.min(limit != null && limit > 0 ? limit : MAX_SEARCH_RESULTS, MAX_SEARCH_RESULTS);
        List<PatientProfile> profiles = patientProfileRepositoryEx.searchInClinic(clinicId, q.trim(), PageRequest.of(0, size));
        return toSearchRows(clinicId, profiles);
    }

    /** Browse every patient in the clinic, paginated — for a list screen with no query typed yet. */
    @Transactional(readOnly = true)
    public Page<PatientSearchRowDtoEx> list(Long clinicId, Pageable pageable) {
        tenant.requireMember(clinicId);
        Page<PatientProfile> page = patientProfileRepositoryEx.findByClinic_Id(clinicId, pageable);
        return new PageImpl<>(toSearchRows(clinicId, page.getContent()), pageable, page.getTotalElements());
    }

    private List<PatientSearchRowDtoEx> toSearchRows(Long clinicId, List<PatientProfile> profiles) {
        if (profiles.isEmpty()) {
            return List.of();
        }

        List<Long> ids = profiles.stream().map(PatientProfile::getId).toList();
        Map<Long, Long> completed = countsByProfile(clinicId, ids, BookingState.DONE);
        Map<Long, Long> noShows = countsByProfile(clinicId, ids, BookingState.NO_SHOW);
        Map<Long, Long> totals = bookingRepositoryEx
            .countByProfile(clinicId, ids)
            .stream()
            .collect(
                Collectors.toMap(BookingRepositoryEx.ProfileStateCount::getProfileId, BookingRepositoryEx.ProfileStateCount::getTotal)
            );
        Map<Long, LocalDate> lastVisits = bookingRepositoryEx
            .lastVisitByProfile(clinicId, ids, BookingState.DONE)
            .stream()
            .filter(r -> r.getLastVisit() != null)
            .collect(
                Collectors.toMap(BookingRepositoryEx.ProfileLastVisit::getProfileId, BookingRepositoryEx.ProfileLastVisit::getLastVisit)
            );

        return profiles
            .stream()
            .map(p -> {
                PatientAccount acc = p.getAccount();
                return new PatientSearchRowDtoEx(
                    p.getId(),
                    p.getFullName(),
                    p.getBirthYear(),
                    p.getGender(),
                    p.getFileNumber(),
                    acc != null ? acc.getId() : null,
                    acc != null ? acc.getPhone() : null,
                    acc != null ? acc.getIsBlocked() : null,
                    completed.getOrDefault(p.getId(), 0L),
                    noShows.getOrDefault(p.getId(), 0L),
                    totals.getOrDefault(p.getId(), 0L),
                    lastVisits.get(p.getId())
                );
            })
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

    private Map<Long, Long> countsByProfile(Long clinicId, List<Long> ids, BookingState state) {
        return bookingRepositoryEx
            .countByProfileAndState(clinicId, ids, state)
            .stream()
            .collect(
                Collectors.toMap(BookingRepositoryEx.ProfileStateCount::getProfileId, BookingRepositoryEx.ProfileStateCount::getTotal)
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
            afterCommit.run(() -> patientAccountSearchRepository.index(created));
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
        afterCommit.run(() -> patientProfileSearchRepository.index(profile));

        return OpsMapperEx.from(account, patientProfileRepositoryEx.findByAccount_IdOrderByIdAsc(account.getId()));
    }
}
