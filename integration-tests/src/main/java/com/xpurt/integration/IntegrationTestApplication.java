package com.xpurt.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Test application for integration tests.
 * Scans all service packages to enable testing across modules.
 */
@SpringBootApplication(scanBasePackages = "com.xpurt")
@EntityScan(basePackages = "com.xpurt")
@EnableJpaRepositories(basePackages = "com.xpurt")
@EnableKafka
public class IntegrationTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(IntegrationTestApplication.class, args);
    }
}

