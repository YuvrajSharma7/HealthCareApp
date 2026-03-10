//package com.healthcare.ehr.event;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
//import org.springframework.cloud.stream.function.StreamBridge;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * FallbackEventConfiguration - Provides fallback beans when messaging is disabled
// */
//@Slf4j
//@Configuration
//public class FallbackEventConfiguration {
//
//    /**
//     * Provide a no-op StreamBridge when messaging is disabled
//     */
//    @Bean
//    @ConditionalOnMissingBean(StreamBridge.class)
//    public StreamBridge noOpStreamBridge() {
//        log.debug("Using no-op StreamBridge - messaging disabled");
//        return true;
////                (destination, payload) -> {
////            log.debug("No-op StreamBridge called with destination: {}", destination);
////            return true;
////        };
//    }
//}
//
//
//
