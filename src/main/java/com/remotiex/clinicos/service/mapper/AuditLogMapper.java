package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.AuditLogDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AuditLog} and its DTO {@link AuditLogDTO}.
 */
@Mapper(componentModel = "spring")
public interface AuditLogMapper extends EntityMapper<AuditLogDTO, AuditLog> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "actorUser", source = "actorUser", qualifiedByName = "userProfileId")
    AuditLogDTO toDto(AuditLog s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
