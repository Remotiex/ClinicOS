package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Clinic} and its DTO {@link ClinicDTO}.
 */
@Mapper(componentModel = "spring")
public interface ClinicMapper extends EntityMapper<ClinicDTO, Clinic> {}
