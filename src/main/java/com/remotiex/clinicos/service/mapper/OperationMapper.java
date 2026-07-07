package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.ExternalLocation;
import com.remotiex.clinicos.domain.Operation;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.ExternalLocationDTO;
import com.remotiex.clinicos.service.dto.OperationDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Operation} and its DTO {@link OperationDTO}.
 */
@Mapper(componentModel = "spring")
public interface OperationMapper extends EntityMapper<OperationDTO, Operation> {
    @Mapping(target = "ownerProfile", source = "ownerProfile", qualifiedByName = "userProfileFullName")
    @Mapping(target = "location", source = "location", qualifiedByName = "externalLocationName")
    OperationDTO toDto(Operation s);

    @Named("userProfileFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserProfileDTO toDtoUserProfileFullName(UserProfile userProfile);

    @Named("externalLocationName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ExternalLocationDTO toDtoExternalLocationName(ExternalLocation externalLocation);
}
