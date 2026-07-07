package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ClinicMember} and its DTO {@link ClinicMemberDTO}.
 */
@Mapper(componentModel = "spring")
public interface ClinicMemberMapper extends EntityMapper<ClinicMemberDTO, ClinicMember> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "userProfile", source = "userProfile", qualifiedByName = "userProfileFullName")
    ClinicMemberDTO toDto(ClinicMember s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("userProfileFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserProfileDTO toDtoUserProfileFullName(UserProfile userProfile);
}
