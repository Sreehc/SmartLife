package com.smartlife.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SmartLifeProperties.class)
public class SmartLifeConfiguration {
}
