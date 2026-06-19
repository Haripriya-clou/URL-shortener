package com.haripriya.urlshortener.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;

/**
 * Standard Application Spring Configurations.
 */
@Configuration
public class AppConfig {

    /**
     * Provide SecureRandom bean to ensure cryptographically strong random numbers.
     */
    @Bean
    public SecureRandom secureRandom() {
        return new SecureRandom();
    }
}
