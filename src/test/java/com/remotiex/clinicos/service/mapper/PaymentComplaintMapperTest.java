package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.PaymentComplaintAsserts.*;
import static com.remotiex.clinicos.domain.PaymentComplaintTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentComplaintMapperTest {

    private PaymentComplaintMapper paymentComplaintMapper;

    @BeforeEach
    void setUp() {
        paymentComplaintMapper = new PaymentComplaintMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPaymentComplaintSample1();
        var actual = paymentComplaintMapper.toEntity(paymentComplaintMapper.toDto(expected));
        assertPaymentComplaintAllPropertiesEquals(expected, actual);
    }
}
