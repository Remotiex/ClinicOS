package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicMessageDTO;
import com.remotiex.clinicos.service.dto.PaymentDTO;
import com.remotiex.clinicos.service.dto.ReceiptDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Receipt} and its DTO {@link ReceiptDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReceiptMapper extends EntityMapper<ReceiptDTO, Receipt> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "payment", source = "payment", qualifiedByName = "paymentId")
    @Mapping(target = "supersedesReceipt", source = "supersedesReceipt", qualifiedByName = "receiptId")
    @Mapping(target = "message", source = "message", qualifiedByName = "clinicMessageId")
    ReceiptDTO toDto(Receipt s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("paymentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentDTO toDtoPaymentId(Payment payment);

    @Named("receiptId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ReceiptDTO toDtoReceiptId(Receipt receipt);

    @Named("clinicMessageId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicMessageDTO toDtoClinicMessageId(ClinicMessage clinicMessage);
}
