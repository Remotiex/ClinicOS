package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.SubstitutionOffer;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.dto.SubstitutionOfferDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SubstitutionOffer} and its DTO {@link SubstitutionOfferDTO}.
 */
@Mapper(componentModel = "spring")
public interface SubstitutionOfferMapper extends EntityMapper<SubstitutionOfferDTO, SubstitutionOffer> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "booking", source = "booking", qualifiedByName = "bookingId")
    @Mapping(target = "shiftInstance", source = "shiftInstance", qualifiedByName = "shiftInstanceId")
    @Mapping(target = "substituteMember", source = "substituteMember", qualifiedByName = "clinicMemberId")
    SubstitutionOfferDTO toDto(SubstitutionOffer s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("bookingId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BookingDTO toDtoBookingId(Booking booking);

    @Named("shiftInstanceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShiftInstanceDTO toDtoShiftInstanceId(ShiftInstance shiftInstance);

    @Named("clinicMemberId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicMemberDTO toDtoClinicMemberId(ClinicMember clinicMember);
}
