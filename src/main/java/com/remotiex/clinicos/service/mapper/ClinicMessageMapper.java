package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMessageDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ClinicMessage} and its DTO {@link ClinicMessageDTO}.
 */
@Mapper(componentModel = "spring")
public interface ClinicMessageMapper extends EntityMapper<ClinicMessageDTO, ClinicMessage> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "booking", source = "booking", qualifiedByName = "bookingId")
    ClinicMessageDTO toDto(ClinicMessage s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("bookingId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BookingDTO toDtoBookingId(Booking booking);
}
