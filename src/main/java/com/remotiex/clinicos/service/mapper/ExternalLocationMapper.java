package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.ExternalLocation;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.ExternalLocationDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ExternalLocation} and its DTO {@link ExternalLocationDTO}.
 */
@Mapper(componentModel = "spring")
public interface ExternalLocationMapper extends EntityMapper<ExternalLocationDTO, ExternalLocation> {
    @Mapping(target = "ownerProfile", source = "ownerProfile", qualifiedByName = "userProfileFullName")
    ExternalLocationDTO toDto(ExternalLocation s);

    @Named("userProfileFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserProfileDTO toDtoUserProfileFullName(UserProfile userProfile);
}
