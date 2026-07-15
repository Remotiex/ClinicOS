package com.remotiex.clinicos.service.ex.dto;

import java.util.List;

/** Per-section outcome of {@code POST /api/ex/clinics/{targetClinicId}/copy-from/{sourceClinicId}}. */
public record CopyClinicResultEx(
    CopySectionResultEx details,
    CopySectionResultEx policy,
    List<CopyStaffRowEx> staff,
    CopyCountResultEx services,
    CopyCountResultEx shifts,
    CopyCountResultEx compensation
) {}
