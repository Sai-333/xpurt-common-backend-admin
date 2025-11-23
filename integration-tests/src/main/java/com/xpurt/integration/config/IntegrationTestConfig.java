package com.xpurt.integration.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import javax.sql.DataSource;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Base configuration for integration tests using Testcontainers.
 * Provides isolated Postgres and Kafka instances.
 */
@TestConfiguration
public class IntegrationTestConfig {

    private static PostgreSQLContainer<?> postgresContainer;
    private static KafkaContainer kafkaContainer;

    static {
        // Start Postgres container
        postgresContainer = new PostgreSQLContainer<>(
                DockerImageName.parse("postgres:15-alpine"))
                .withDatabaseName("xpurt_test")
                .withUsername("test")
                .withPassword("test");
        postgresContainer.start();

        // Start Kafka container
        kafkaContainer = new KafkaContainer(
                DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));
        kafkaContainer.start();
    }

    @Bean
    @Primary
    public DataSource testDataSource() {
        return new org.springframework.jdbc.datasource.SingleConnectionDataSource(
                postgresContainer.getJdbcUrl(),
                postgresContainer.getUsername(),
                postgresContainer.getPassword(),
                true
        );
    }

    @Bean
    public String kafkaBootstrapServers() {
        return kafkaContainer.getBootstrapServers();
    }

    @Bean
    public BlockingQueue<Object> eventQueue() {
        return new LinkedBlockingQueue<>();
    }

    public static PostgreSQLContainer<?> getPostgresContainer() {
        return postgresContainer;
    }

    public static KafkaContainer getKafkaContainer() {
        return kafkaContainer;
    }
}

