package com.remotiex.clinicos.config.ex;

import com.remotiex.clinicos.service.ex.SlackPropertiesEx;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SlackPropertiesEx.class)
public class SlackConfigurationEx {}
