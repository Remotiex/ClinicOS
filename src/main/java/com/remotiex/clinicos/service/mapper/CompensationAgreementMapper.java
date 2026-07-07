package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.CompensationAgreementDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CompensationAgreement} and its DTO {@link CompensationAgreementDTO}.
 */
@Mapper(componentModel = "spring")
public interface CompensationAgreementMapper extends EntityMapper<CompensationAgreementDTO, CompensationAgreement> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "doctorMember", source = "doctorMember", qualifiedByName = "clinicMemberId")
    CompensationAgreementDTO toDto(CompensationAgreement s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("clinicMemberId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicMemberDTO toDtoClinicMemberId(ClinicMember clinicMember);
}
