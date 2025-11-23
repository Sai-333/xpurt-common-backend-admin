package com.xpurt.integration.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Seeds test data for integration tests.
 * Creates personas: 2 orgs, 3 users, 5 jobs, 5 candidates.
 */
@Component
public class TestDataSeeder {

    private final JdbcTemplate jdbcTemplate;

    // Persona IDs (public for test access)
    public static final UUID ALICE_ACCOUNT_ID = UUID.randomUUID();
    public static final UUID RAJ_ACCOUNT_ID = UUID.randomUUID();
    public static final UUID PRIYA_ACCOUNT_ID = UUID.randomUUID();
    public static final UUID PLATFORM_ADMIN_ID = UUID.randomUUID();

    public static final UUID BETACORP_ORG_ID = UUID.randomUUID();
    public static final UUID TECHSTART_ORG_ID = UUID.randomUUID();

    public TestDataSeeder(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Seeds all test data for personas.
     */
    public void seedAll() {
        seedAccounts();
        seedOrganizations();
        seedOrgUsers();
        seedCandidateProfiles();
        seedSkills();
        seedCandidateSkills();
        seedSubscriptionPlans();
        seedSubscriptions();
        seedJobs();
        seedJobRequiredSkills();
    }

    private void seedAccounts() {
        // Alice - Candidate
        jdbcTemplate.update("""
            INSERT INTO account (id, email, password_hash, type, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """, ALICE_ACCOUNT_ID, "alice@example.com", "$2a$10$dummy", "CANDIDATE", true, Instant.now(), Instant.now());

        // Raj - Employer (BetaCorp Owner)
        jdbcTemplate.update("""
            INSERT INTO account (id, email, password_hash, type, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """, RAJ_ACCOUNT_ID, "raj@betacorp.com", "$2a$10$dummy", "EMPLOYER", true, Instant.now(), Instant.now());

        // Priya - HR User (will be invited)
        jdbcTemplate.update("""
            INSERT INTO account (id, email, password_hash, type, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """, PRIYA_ACCOUNT_ID, "priya@betacorp.com", "$2a$10$dummy", "EMPLOYER", true, Instant.now(), Instant.now());

        // Platform Admin
        jdbcTemplate.update("""
            INSERT INTO account (id, email, password_hash, type, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """, PLATFORM_ADMIN_ID, "admin@xpurt.com", "$2a$10$dummy", "ADMIN", true, Instant.now(), Instant.now());

        // Additional candidates for testing
        for (int i = 1; i <= 4; i++) {
            jdbcTemplate.update("""
                INSERT INTO account (id, email, password_hash, type, active, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), "candidate" + i + "@example.com", "$2a$10$dummy", "CANDIDATE", true, Instant.now(), Instant.now());
        }
    }

    private void seedOrganizations() {
        // BetaCorp
        jdbcTemplate.update("""
            INSERT INTO organization (id, name, domain, website, industry, size, city, country, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, BETACORP_ORG_ID, "BetaCorp", "betacorp.com", "https://betacorp.com", "Technology", "MEDIUM",
                "San Francisco", "USA", true, Instant.now(), Instant.now());

        // TechStart
        jdbcTemplate.update("""
            INSERT INTO organization (id, name, domain, website, industry, size, city, country, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, TECHSTART_ORG_ID, "TechStart", "techstart.io", "https://techstart.io", "Software", "STARTUP",
                "Austin", "USA", true, Instant.now(), Instant.now());
    }

    private void seedOrgUsers() {
        // Raj as BetaCorp Owner
        jdbcTemplate.update("""
            INSERT INTO org_user (id, org_id, account_id, role, seat_consumed, joined_at, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """, UUID.randomUUID(), BETACORP_ORG_ID, RAJ_ACCOUNT_ID, "OWNER", true, Instant.now(), Instant.now(), Instant.now());
    }

    private void seedCandidateProfiles() {
        // Alice's profile
        jdbcTemplate.update("""
            INSERT INTO candidate_profile (id, account_id, first_name, last_name, location, remote_preference, salary_min, salary_max, currency, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, UUID.randomUUID(), ALICE_ACCOUNT_ID, "Alice", "Johnson", "San Francisco, CA", "HYBRID", 80000, 120000, "USD", Instant.now(), Instant.now());

        // Additional candidate profiles
        for (int i = 1; i <= 4; i++) {
            UUID accountId = jdbcTemplate.queryForObject(
                "SELECT id FROM account WHERE email = ?", UUID.class, "candidate" + i + "@example.com");
            jdbcTemplate.update("""
                INSERT INTO candidate_profile (id, account_id, first_name, last_name, location, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), accountId, "Candidate" + i, "Test", "Location" + i, Instant.now(), Instant.now());
        }
    }

    private void seedSkills() {
        String[] skills = {"Java", "Python", "JavaScript", "React", "Spring Boot", "PostgreSQL", "Kafka", "Docker", "AWS", "Kubernetes"};
        for (String skill : skills) {
            jdbcTemplate.update("""
                INSERT INTO skill (id, name, category, created_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (name) DO NOTHING
                """, UUID.randomUUID(), skill, "Technical", Instant.now());
        }
    }

    private void seedCandidateSkills() {
        // Alice's skills
        UUID aliceProfileId = jdbcTemplate.queryForObject(
            "SELECT id FROM candidate_profile WHERE account_id = ?", UUID.class, ALICE_ACCOUNT_ID);
        
        String[] aliceSkills = {"Java", "Spring Boot", "PostgreSQL", "Kafka"};
        for (String skillName : aliceSkills) {
            UUID skillId = jdbcTemplate.queryForObject(
                "SELECT id FROM skill WHERE name = ?", UUID.class, skillName);
            jdbcTemplate.update("""
                INSERT INTO candidate_skill (id, candidate_profile_id, skill_id, proficiency_level, years_of_experience, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), aliceProfileId, skillId, "ADVANCED", 5, Instant.now());
        }
    }

    private void seedSubscriptionPlans() {
        jdbcTemplate.update("""
            INSERT INTO subscription_plan (id, name, description, plan_type, price_per_seat_monthly, currency, seat_min, seat_max, features, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (name) DO NOTHING
            """, UUID.randomUUID(), "Professional", "Professional plan", "PROFESSIONAL", 99.00, "USD", 1, 50,
                "{\"features\": [\"unlimited_jobs\", \"advanced_analytics\"]}", true, Instant.now(), Instant.now());
    }

    private void seedSubscriptions() {
        UUID planId = jdbcTemplate.queryForObject(
            "SELECT id FROM subscription_plan WHERE name = ?", UUID.class, "Professional");
        
        Instant now = Instant.now();
        Instant periodEnd = now.plus(30, ChronoUnit.DAYS);
        
        jdbcTemplate.update("""
            INSERT INTO organization_subscription (id, org_id, plan_id, seats_purchased, seats_used, billing_cycle, status, current_period_start, current_period_end, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, UUID.randomUUID(), BETACORP_ORG_ID, planId, 5, 1, "MONTHLY", "ACTIVE", now, periodEnd, now, now);
    }

    private void seedJobs() {
        // Create 5 jobs for BetaCorp
        String[] jobTitles = {
            "Senior Java Developer",
            "Full Stack Engineer",
            "DevOps Engineer",
            "Product Manager",
            "Data Engineer"
        };
        
        for (int i = 0; i < 5; i++) {
            UUID jobId = UUID.randomUUID();
            jdbcTemplate.update("""
                INSERT INTO job_posting (id, org_id, title, description, requirements, location, remote_type, salary_min, salary_max, currency, employment_type, status, published_at, created_by, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, jobId, BETACORP_ORG_ID, jobTitles[i], "Job description for " + jobTitles[i],
                "Requirements for " + jobTitles[i], "San Francisco, CA", "HYBRID", 100000 + i * 10000,
                150000 + i * 10000, "USD", "FULL_TIME", i < 3 ? "PUBLISHED" : "DRAFT",
                i < 3 ? Instant.now() : null, RAJ_ACCOUNT_ID, Instant.now(), Instant.now());
        }
    }

    private void seedJobRequiredSkills() {
        // Add required skills to first job
        UUID firstJobId = jdbcTemplate.queryForObject(
            "SELECT id FROM job_posting WHERE title = ? LIMIT 1", UUID.class, "Senior Java Developer");
        
        String[] requiredSkills = {"Java", "Spring Boot", "PostgreSQL"};
        for (String skillName : requiredSkills) {
            UUID skillId = jdbcTemplate.queryForObject(
                "SELECT id FROM skill WHERE name = ?", UUID.class, skillName);
            jdbcTemplate.update("""
                INSERT INTO job_required_skill (id, job_posting_id, skill_id, required, min_proficiency, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), firstJobId, skillId, true, "ADVANCED", Instant.now());
        }
    }
}

