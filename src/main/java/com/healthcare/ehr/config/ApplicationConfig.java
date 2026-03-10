package com.healthcare.ehr.config;

import org.modelmapper.ModelMapper;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application Configuration - Bean definitions
 */
@Configuration
public class ApplicationConfig {

    /**
     * ModelMapper bean for DTO conversion
     */
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    /**
     * Cache Manager bean for caching support
     */
    @Bean
    public ConcurrentMapCacheManager cacheManager() {
        return new ConcurrentMapCacheManager("patientRecords");
    }
}
