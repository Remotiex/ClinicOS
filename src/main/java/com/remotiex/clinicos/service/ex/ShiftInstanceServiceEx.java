package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftTemplateRepositoryEx;
import com.remotiex.clinicos.repository.search.ShiftInstanceSearchRepository;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Turns recurring weekly {@link ShiftTemplate}s into dated {@link ShiftInstance}s. Bookings attach to
 * INSTANCES (which carry capacity + the queue counter), never to templates.
 *
 * <p>Materialization is <b>on demand</b> (when a day/week is first viewed or booked) and idempotent:
 * the {@code unique(template_id, date)} index guarantees at most one instance per template per date.
 * If two requests race, one hits the constraint — the caller retries and finds the committed row.
 */
@Service
@Transactional
public class ShiftInstanceServiceEx {

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ShiftTemplateRepositoryEx shiftTemplateRepositoryEx;
    private final ShiftInstanceRepositoryEx shiftInstanceRepositoryEx;
    private final ShiftInstanceSearchRepository shiftInstanceSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public ShiftInstanceServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ShiftTemplateRepositoryEx shiftTemplateRepositoryEx,
        ShiftInstanceRepositoryEx shiftInstanceRepositoryEx,
        ShiftInstanceSearchRepository shiftInstanceSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.shiftTemplateRepositoryEx = shiftTemplateRepositoryEx;
        this.shiftInstanceRepositoryEx = shiftInstanceRepositoryEx;
        this.shiftInstanceSearchRepository = shiftInstanceSearchRepository;
        this.afterCommit = afterCommit;
    }

    /** LocalDate → the weekday convention used by ShiftTemplate: 0=Sunday … 6=Saturday. */
    static int weekdayOf(LocalDate date) {
        return date.getDayOfWeek().getValue() % 7; // Mon=1..Sun=7 → Sun=0..Sat=6
    }

    /** Materialize (if needed) and return every shift in [from, to]. Drives the day + week calendars. */
    public List<ShiftInstanceDtoEx> listRange(Long clinicId, LocalDate from, LocalDate to) {
        tenant.requireMember(clinicId);
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'to' must not be before 'from'");
        }
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        List<ShiftTemplate> templates = shiftTemplateRepositoryEx.findByClinic_IdOrderByWeekdayAscStartTimeAsc(clinicId);
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            int weekday = weekdayOf(date);
            for (ShiftTemplate template : templates) {
                if (Boolean.TRUE.equals(template.getActive()) && template.getWeekday() != null && template.getWeekday() == weekday) {
                    materialize(clinic, template, date);
                }
            }
        }

        return shiftInstanceRepositoryEx
            .findByClinic_IdAndDateBetweenOrderByDateAscStartTimeAsc(clinicId, from, to)
            .stream()
            .map(OpsMapperEx::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public ShiftInstanceDtoEx getInstance(Long clinicId, Long shiftInstanceId) {
        tenant.requireMember(clinicId);
        return OpsMapperEx.from(
            shiftInstanceRepositoryEx
                .findOneByIdAndClinic_Id(shiftInstanceId, clinicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found"))
        );
    }

    /** Find-or-create the instance for (template, date). Capacity + times are copied from the template. */
    private ShiftInstance materialize(Clinic clinic, ShiftTemplate template, LocalDate date) {
        return shiftInstanceRepositoryEx
            .findOneByTemplate_IdAndDate(template.getId(), date)
            .orElseGet(() -> {
                ShiftInstance created = new ShiftInstance()
                    .clinic(clinic)
                    .template(template)
                    .doctorMember(template.getDoctorMember())
                    .date(date)
                    .startTime(template.getStartTime())
                    .endTime(template.getEndTime())
                    .capacity(template.getCapacity())
                    .status(ShiftStatus.SCHEDULED)
                    .nextQueueNumber(1);
                shiftInstanceRepositoryEx.save(created);
                afterCommit.run(() -> shiftInstanceSearchRepository.index(created));
                return created;
            });
    }
}
