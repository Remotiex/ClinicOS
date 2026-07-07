package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import com.remotiex.clinicos.service.dto.PaymentDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Payment} and its DTO {@link PaymentDTO}.
 */
@Mapper(componentModel = "spring")
public interface PaymentMapper extends EntityMapper<PaymentDTO, Payment> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "booking", source = "booking", qualifiedByName = "bookingId")
    @Mapping(target = "transaction", source = "transaction", qualifiedByName = "ledgerTransactionId")
    @Mapping(target = "verifiedBy", source = "verifiedBy", qualifiedByName = "userProfileId")
    PaymentDTO toDto(Payment s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("bookingId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BookingDTO toDtoBookingId(Booking booking);

    @Named("ledgerTransactionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LedgerTransactionDTO toDtoLedgerTransactionId(LedgerTransaction ledgerTransaction);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
