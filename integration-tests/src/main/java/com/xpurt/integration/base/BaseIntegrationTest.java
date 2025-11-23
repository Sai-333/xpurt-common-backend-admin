package com.xpurt.integration.base;

import com.xpurt.integration.config.IntegrationTestConfig;
import com.xpurt.integration.util.TestDataSeeder;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;

import javax.sql.DataSource;
import java.io.File;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Base class for all integration tests.
 * Sets up Testcontainers, runs Flyway migrations, and provides test utilities.
 */
@SpringBootTest(classes = com.xpurt.integration.IntegrationTestApplication.class, webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @LocalServerPort
    protected int port;

    @Autowired
    protected DataSource dataSource;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    protected TestDataSeeder testDataSeeder;

    @Value("${server.servlet.context-path:}")
    protected String contextPath;

    protected String baseUrl;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Use existing database instead of Testcontainers
        String dbUrl = System.getProperty("test.db.url", "jdbc:postgresql://localhost:5432/xpurt_db");
        String dbUser = System.getProperty("test.db.user", "postgres");
        String dbPassword = System.getProperty("test.db.password", "postgres");
        String kafkaServers = System.getProperty("test.kafka.servers", "localhost:9092");

        registry.add("spring.datasource.url", () -> dbUrl);
        registry.add("spring.datasource.username", () -> dbUser);
        registry.add("spring.datasource.password", () -> dbPassword);
        registry.add("spring.kafka.bootstrap-servers", () -> kafkaServers);
        registry.add("spring.kafka.consumer.group-id", () -> "test-group");
        
        // Mock external services
        registry.add("storage.type", () -> "file");
        registry.add("storage.file.base-path", () -> "/tmp/xpurt-test-storage");
        registry.add("email.enabled", () -> "false");
        registry.add("sms.enabled", () -> "false");
    }

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + contextPath;
        
        // Run Flyway migrations from all service modules
        String projectRoot = System.getProperty("user.dir");
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations(
                        "filesystem:" + projectRoot + "/account-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/organization-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/job-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/application-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/screening-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/interview-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/billing-service/src/main/resources/db/migration",
                        "filesystem:" + projectRoot + "/notification-service/src/main/resources/db/migration"
                )
                .baselineOnMigrate(true)
                .load();
        flyway.migrate();
    }
}

