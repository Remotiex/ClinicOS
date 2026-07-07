package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.LedgerAccountDTO;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link LedgerAccount} and its DTO {@link LedgerAccountDTO}.
 */
@Mapper(componentModel = "spring")
public interface LedgerAccountMapper extends EntityMapper<LedgerAccountDTO, LedgerAccount> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "doctorMember", source = "doctorMember", qualifiedByName = "clinicMemberId")
    @Mapping(target = "patientAccount", source = "patientAccount", qualifiedByName = "patientAccountId")
    LedgerAccountDTO toDto(LedgerAccount s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("clinicMemberId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicMemberDTO toDtoClinicMemberId(ClinicMember clinicMember);

    @Named("patientAccountId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PatientAccountDTO toDtoPatientAccountId(PatientAccount patientAccount);
}
