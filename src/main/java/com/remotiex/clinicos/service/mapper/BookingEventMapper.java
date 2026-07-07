package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingEvent;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.BookingEventDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link BookingEvent} and its DTO {@link BookingEventDTO}.
 */
@Mapper(componentModel = "spring")
public interface BookingEventMapper extends EntityMapper<BookingEventDTO, BookingEvent> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "booking", source = "booking", qualifiedByName = "bookingId")
    @Mapping(target = "actorUser", source = "actorUser", qualifiedByName = "userProfileId")
    BookingEventDTO toDto(BookingEvent s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("bookingId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BookingDTO toDtoBookingId(Booking booking);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
