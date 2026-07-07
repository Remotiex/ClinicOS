package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.dto.ShiftTemplateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ShiftInstance} and its DTO {@link ShiftInstanceDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShiftInstanceMapper extends EntityMapper<ShiftInstanceDTO, ShiftInstance> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "template", source = "template", qualifiedByName = "shiftTemplateId")
    @Mapping(target = "doctorMember", source = "doctorMember", qualifiedByName = "clinicMemberId")
    @Mapping(target = "substituteMember", source = "substituteMember", qualifiedByName = "clinicMemberId")
    ShiftInstanceDTO toDto(ShiftInstance s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("shiftTemplateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShiftTemplateDTO toDtoShiftTemplateId(ShiftTemplate shiftTemplate);

    @Named("clinicMemberId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicMemberDTO toDtoClinicMemberId(ClinicMember clinicMember);
}
