package com.remotiex.clinicos.service.mapper;

import static com.remotiex.clinicos.domain.ServiceItemAsserts.*;
import static com.remotiex.clinicos.domain.ServiceItemTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceItemMapperTest {

    private ServiceItemMapper serviceItemMapper;

    @BeforeEach
    void setUp() {
        serviceItemMapper = new ServiceItemMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getServiceItemSample1();
        var actual = serviceItemMapper.toEntity(serviceItemMapper.toDto(expected));
        assertServiceItemAllPropertiesEquals(expected, actual);
    }
}
