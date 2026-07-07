package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link LedgerTransaction} and its DTO {@link LedgerTransactionDTO}.
 */
@Mapper(componentModel = "spring")
public interface LedgerTransactionMapper extends EntityMapper<LedgerTransactionDTO, LedgerTransaction> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "booking", source = "booking", qualifiedByName = "bookingId")
    @Mapping(target = "shiftInstance", source = "shiftInstance", qualifiedByName = "shiftInstanceId")
    @Mapping(target = "reversesTransaction", source = "reversesTransaction", qualifiedByName = "ledgerTransactionId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userProfileId")
    LedgerTransactionDTO toDto(LedgerTransaction s);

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

    @Named("ledgerTransactionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LedgerTransactionDTO toDtoLedgerTransactionId(LedgerTransaction ledgerTransaction);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
