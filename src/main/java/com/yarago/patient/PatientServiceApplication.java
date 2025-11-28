package com.yarago.patient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Patient Service Application
 * Handles patient registration, management, and history
 */
@SpringBootApplication(scanBasePackages = {"com.yarago.patient", "com.yarago.common"})
@EnableDiscoveryClient
@EnableCaching
@EnableJpaAuditing
public class PatientServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PatientServiceApplication.class, args);
    }
}
