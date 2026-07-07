package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.ServiceItemDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ServiceItem} and its DTO {@link ServiceItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface ServiceItemMapper extends EntityMapper<ServiceItemDTO, ServiceItem> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "doctorMember", source = "doctorMember", qualifiedByName = "clinicMemberId")
    ServiceItemDTO toDto(ServiceItem s);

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
