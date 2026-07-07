package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import com.remotiex.clinicos.service.dto.PaymentComplaintDTO;
import com.remotiex.clinicos.service.dto.ReceiptDTO;
import com.remotiex.clinicos.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PaymentComplaint} and its DTO {@link PaymentComplaintDTO}.
 */
@Mapper(componentModel = "spring")
public interface PaymentComplaintMapper extends EntityMapper<PaymentComplaintDTO, PaymentComplaint> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "receipt", source = "receipt", qualifiedByName = "receiptId")
    @Mapping(target = "resolvedBy", source = "resolvedBy", qualifiedByName = "userProfileId")
    @Mapping(target = "resolutionTransaction", source = "resolutionTransaction", qualifiedByName = "ledgerTransactionId")
    PaymentComplaintDTO toDto(PaymentComplaint s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("receiptId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ReceiptDTO toDtoReceiptId(Receipt receipt);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("ledgerTransactionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LedgerTransactionDTO toDtoLedgerTransactionId(LedgerTransaction ledgerTransaction);
}
