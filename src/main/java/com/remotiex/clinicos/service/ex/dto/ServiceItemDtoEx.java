package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import java.math.BigDecimal;

public record ServiceItemDtoEx(
    Long id,
    ServiceKind kind,
    String nameAr,
    BigDecimal price,
    Integer followupWindowDays,
    BigDecimal followupPrice,
    Boolean active,
    Long doctorMemberId,
    String doctorName
) {}
