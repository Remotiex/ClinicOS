package com.remotiex.clinicos.config.ex;

import com.remotiex.clinicos.service.ex.ProofStoragePropertiesEx;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ProofStoragePropertiesEx.class)
public class ProofStorageConfigurationEx {}
