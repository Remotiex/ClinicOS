package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.WaitlistEntry;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.PatientProfileDTO;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.dto.WaitlistEntryDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link WaitlistEntry} and its DTO {@link WaitlistEntryDTO}.
 */
@Mapper(componentModel = "spring")
public interface WaitlistEntryMapper extends EntityMapper<WaitlistEntryDTO, WaitlistEntry> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "shiftInstance", source = "shiftInstance", qualifiedByName = "shiftInstanceId")
    @Mapping(target = "profile", source = "profile", qualifiedByName = "patientProfileId")
    WaitlistEntryDTO toDto(WaitlistEntry s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("shiftInstanceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShiftInstanceDTO toDtoShiftInstanceId(ShiftInstance shiftInstance);

    @Named("patientProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PatientProfileDTO toDtoPatientProfileId(PatientProfile patientProfile);
}
