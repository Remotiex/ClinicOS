package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.DayCloseDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DayClose} and its DTO {@link DayCloseDTO}.
 */
@Mapper(componentModel = "spring")
public interface DayCloseMapper extends EntityMapper<DayCloseDTO, DayClose> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "closedBy", source = "closedBy", qualifiedByName = "userProfileId")
    DayCloseDTO toDto(DayClose s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
