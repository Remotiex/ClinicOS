package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.DoctorOverviewServiceEx;
import com.remotiex.clinicos.service.ex.MeServiceEx;
import com.remotiex.clinicos.service.ex.dto.DoctorOverviewDtoEx;
import com.remotiex.clinicos.service.ex.dto.MeDtoEx;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The authenticated caller's identity + clinic memberships. Requires a valid JWT. */
@RestController
@RequestMapping("/api/ex")
public class MeResourceEx {

    private final MeServiceEx meService;
    private final DoctorOverviewServiceEx doctors;

    public MeResourceEx(MeServiceEx meService, DoctorOverviewServiceEx doctors) {
        this.doctors = doctors;
        this.meService = meService;
    }

    @GetMapping("/me")
    public MeDtoEx me() {
        return meService.me();
    }

    /** Every clinic where the caller is a doctor: the coming week, and what each clinic owes. */
    @GetMapping("/me/doctor-overview")
    public DoctorOverviewDtoEx doctorOverview() {
        try {
            return doctors.overview();
        } catch (DataIntegrityViolationException raced) {
            return doctors.overview(); // someone else opened the same new day first; their shifts are there now
        }
    }
}
