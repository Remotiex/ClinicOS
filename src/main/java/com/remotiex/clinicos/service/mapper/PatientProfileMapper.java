package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import com.remotiex.clinicos.service.dto.PatientProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PatientProfile} and its DTO {@link PatientProfileDTO}.
 */
@Mapper(componentModel = "spring")
public interface PatientProfileMapper extends EntityMapper<PatientProfileDTO, PatientProfile> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "account", source = "account", qualifiedByName = "patientAccountId")
    PatientProfileDTO toDto(PatientProfile s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("patientAccountId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PatientAccountDTO toDtoPatientAccountId(PatientAccount patientAccount);
}
