package com.remotiex.clinicos.config.ex;

import com.remotiex.clinicos.service.ex.PaymobPropertiesEx;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PaymobPropertiesEx.class)
public class PaymobConfigurationEx {}
