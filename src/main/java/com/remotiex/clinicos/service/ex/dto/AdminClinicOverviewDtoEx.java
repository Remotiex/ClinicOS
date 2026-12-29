package com.remotiex.clinicos.service.ex.dto;

import java.util.List;

/**
 * Read-only, cross-tenant snapshot of a clinic's full configuration for the super-admin dashboard.
 * {@code activePolicy} may be null (no policy published yet).
 */
public record AdminClinicOverviewDtoEx(
    AdminClinicRowEx summary,
    ClinicSettingsDtoEx settings,
    ClinicPolicyDtoEx activePolicy,
    List<StaffDtoEx> staff,
    List<ServiceItemDtoEx> services,
    List<ShiftTemplateDtoEx> shifts,
    List<CompensationDtoEx> compensation
) {}
