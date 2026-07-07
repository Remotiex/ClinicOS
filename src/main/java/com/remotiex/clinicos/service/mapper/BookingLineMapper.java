package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.BookingLineDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ServiceItemDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link BookingLine} and its DTO {@link BookingLineDTO}.
 */
@Mapper(componentModel = "spring")
public interface BookingLineMapper extends EntityMapper<BookingLineDTO, BookingLine> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "booking", source = "booking", qualifiedByName = "bookingId")
    @Mapping(target = "serviceItem", source = "serviceItem", qualifiedByName = "serviceItemId")
    @Mapping(target = "addedBy", source = "addedBy", qualifiedByName = "userProfileId")
    BookingLineDTO toDto(BookingLine s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("bookingId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BookingDTO toDtoBookingId(Booking booking);

    @Named("serviceItemId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ServiceItemDTO toDtoServiceItemId(ServiceItem serviceItem);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
