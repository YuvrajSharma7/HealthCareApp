package com.healthcare.ehr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * EHR Microservice Application - Main entry point
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@ComponentScan(basePackages = "com.healthcare.ehr")
public class EHRMicroserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EHRMicroserviceApplication.class, args);
    }
}


