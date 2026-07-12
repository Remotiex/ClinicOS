package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import java.time.LocalDate;

public record CompensationDtoEx(
    Long id,
    Long doctorMemberId,
    CompModel model,
    String paramsJson,
    CollectionBy collectionBy,
    LocalDate effectiveFrom,
    LocalDate effectiveTo
) {}
