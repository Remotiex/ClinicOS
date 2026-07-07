package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.ShiftTemplateDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ShiftTemplate} and its DTO {@link ShiftTemplateDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShiftTemplateMapper extends EntityMapper<ShiftTemplateDTO, ShiftTemplate> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "doctorMember", source = "doctorMember", qualifiedByName = "clinicMemberId")
    ShiftTemplateDTO toDto(ShiftTemplate s);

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
