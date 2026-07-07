package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicPolicyDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ClinicPolicy} and its DTO {@link ClinicPolicyDTO}.
 */
@Mapper(componentModel = "spring")
public interface ClinicPolicyMapper extends EntityMapper<ClinicPolicyDTO, ClinicPolicy> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    ClinicPolicyDTO toDto(ClinicPolicy s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);
}
