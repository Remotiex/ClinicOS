package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PatientAccount} and its DTO {@link PatientAccountDTO}.
 */
@Mapper(componentModel = "spring")
public interface PatientAccountMapper extends EntityMapper<PatientAccountDTO, PatientAccount> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    PatientAccountDTO toDto(PatientAccount s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);
}
