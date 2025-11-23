package com.xpurt.integration.persona;

import com.xpurt.integration.base.BaseIntegrationTest;
import com.xpurt.integration.util.ApiTestHelper;
import com.xpurt.integration.util.DbAssertionHelper;
import com.xpurt.integration.util.TestDataSeeder;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Employer Owner Persona Test Suite - "Raj" (BetaCorp Owner)
 * 
 * Tests the complete employer owner journey:
 * - Create organization
 * - Choose subscription plan (mock payment)
 * - Purchase seats
 * - Invite HR user (seat_consumed true)
 * - Post job
 * - Shortlist candidate
 * - Assign assessment
 * - Schedule interview (ICS/email)
 * - Issue offer/hire
 * - View invoices
 */
@DisplayName("Employer Owner Persona - Raj (BetaCorp)")
public class EmployerOwnerPersonaTest extends BaseIntegrationTest {

    @Autowired
    private ApiTestHelper apiHelper;

    @Autowired
    private DbAssertionHelper dbHelper;

    @Autowired
    private TestDataSeeder testDataSeeder;

    private String rajToken;
    private UUID rajAccountId;
    private UUID betacorpOrgId;
    private UUID priyaAccountId;
    private UUID jobId;
    private UUID applicationId;
    private UUID subscriptionId;

    @BeforeEach
    void setUpPersona() {
        testDataSeeder.seedAll();
        rajAccountId = TestDataSeeder.RAJ_ACCOUNT_ID;
        betacorpOrgId = TestDataSeeder.BETACORP_ORG_ID;
        priyaAccountId = TestDataSeeder.PRIYA_ACCOUNT_ID;
        apiHelper.setBaseUrl(baseUrl);
    }

    @Test
    @DisplayName("Raj creates a new organization")
    void testCreateOrganization() {
        rajToken = loginAsRaj();

        Map<String, Object> orgRequest = new HashMap<>();
        orgRequest.put("name", "NewCorp");
        orgRequest.put("domain", "newcorp.com");
        orgRequest.put("website", "https://newcorp.com");
        orgRequest.put("industry", "Technology");
        orgRequest.put("size", "SMALL");
        orgRequest.put("city", "Seattle");
        orgRequest.put("country", "USA");

        Response response = apiHelper.post("/orgs", orgRequest, rajToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("data.id", notNullValue());

        UUID newOrgId = UUID.fromString(response.then().extract().jsonPath().getString("data.id"));
        assertThat(dbHelper.organizationExists(newOrgId)).isTrue();
        assertThat(dbHelper.orgUserExists(newOrgId, rajAccountId)).isTrue();
        assertThat(dbHelper.orgUserHasRole(newOrgId, rajAccountId, "OWNER")).isTrue();
    }

    @Test
    @DisplayName("Raj chooses subscription plan and purchases seats")
    void testChooseSubscriptionPlan() {
        rajToken = loginAsRaj();

        // Get available plans
        Response plansResponse = apiHelper.get("/subscription-plans", rajToken);
        plansResponse.then().statusCode(200);

        UUID planId = UUID.fromString(plansResponse.then().extract().jsonPath().getString("data[0].id"));

        // Create subscription
        Map<String, Object> subscriptionRequest = new HashMap<>();
        subscriptionRequest.put("orgId", betacorpOrgId);
        subscriptionRequest.put("planId", planId);
        subscriptionRequest.put("seatsPurchased", 5);
        subscriptionRequest.put("billingCycle", "MONTHLY");

        Response response = apiHelper.post("/orgs/" + betacorpOrgId + "/subscription", subscriptionRequest, rajToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true));

        subscriptionId = UUID.fromString(response.then().extract().jsonPath().getString("data.id"));

        // Mock payment processing
        // In real scenario, this would call payment provider webhook
        mockPaymentWebhook(subscriptionId);

        // Verify subscription created
        assertThat(dbHelper.getSeatsPurchased(betacorpOrgId)).isEqualTo(5);
        assertThat(dbHelper.getSeatsUsed(betacorpOrgId)).isEqualTo(1); // Raj already consumes 1 seat

        // Verify SubscriptionCreatedEvent was published
    }

    @Test
    @DisplayName("Raj invites HR user (Priya) and seat is consumed")
    void testInviteHRUser() {
        rajToken = loginAsRaj();

        Map<String, Object> inviteRequest = new HashMap<>();
        inviteRequest.put("email", "priya@betacorp.com");
        inviteRequest.put("role", "HR_MANAGER");
        inviteRequest.put("seatConsumed", true);

        Response response = apiHelper.post("/orgs/" + betacorpOrgId + "/invite", inviteRequest, rajToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.inviteToken", notNullValue());

        String inviteToken = response.then().extract().jsonPath().getString("data.inviteToken");

        // Verify invite created in DB
        // Verify seat count updated
        assertThat(dbHelper.getSeatsUsed(betacorpOrgId)).isEqualTo(2); // Raj + Priya

        // Verify OrgUserInvitedEvent was published

        // Test invite validation
        Response validateResponse = apiHelper.get("/auth/invite/validate?token=" + inviteToken);
        validateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Test seat enforcement - try to invite more users than seats
        // This should fail if seats are exhausted
    }

    @Test
    @DisplayName("Raj posts a job")
    void testPostJob() {
        rajToken = loginAsRaj();

        Map<String, Object> jobRequest = new HashMap<>();
        jobRequest.put("title", "Senior Backend Engineer");
        jobRequest.put("description", "We are looking for an experienced backend engineer...");
        jobRequest.put("requirements", "5+ years Java, Spring Boot, PostgreSQL");
        jobRequest.put("responsibilities", "Design and develop backend services");
        jobRequest.put("location", "San Francisco, CA");
        jobRequest.put("remoteType", "HYBRID");
        jobRequest.put("salaryMin", 120000);
        jobRequest.put("salaryMax", 180000);
        jobRequest.put("currency", "USD");
        jobRequest.put("employmentType", "FULL_TIME");
        jobRequest.put("tags", new String[]{"Java", "Backend", "Spring"});
        jobRequest.put("requiredSkillIds", getRequiredSkillIds());

        Response response = apiHelper.post("/jobs/orgs/" + betacorpOrgId + "/jobs", jobRequest, rajToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("data.id", notNullValue());

        jobId = UUID.fromString(response.then().extract().jsonPath().getString("data.id"));
        assertThat(dbHelper.jobExists(jobId)).isTrue();
        assertThat(dbHelper.getJobStatus(jobId)).isEqualTo("DRAFT");

        // Publish job
        Map<String, Object> publishRequest = new HashMap<>();
        publishRequest.put("status", "PUBLISHED");

        Response publishResponse = apiHelper.patch("/jobs/" + jobId + "/status", publishRequest, rajToken);
        publishResponse.then().statusCode(200);

        assertThat(dbHelper.getJobStatus(jobId)).isEqualTo("PUBLISHED");

        // Verify JobPublishedEvent was published
        // Verify search index updated (via search-worker)
    }

    @Test
    @DisplayName("Raj shortlists a candidate")
    void testShortlistCandidate() {
        rajToken = loginAsRaj();
        applicationId = createTestApplication();

        Map<String, Object> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "SHORTLISTED");
        statusUpdate.put("notes", "Strong candidate, proceed to assessment");

        Response response = apiHelper.patch("/applications/" + applicationId + "/status", statusUpdate, rajToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        assertThat(dbHelper.getApplicationStatus(applicationId)).isEqualTo("SHORTLISTED");

        // Verify notification sent to candidate
        UUID candidateAccountId = getCandidateAccountId(applicationId);
        assertThat(dbHelper.notificationExists(candidateAccountId, "APPLICATION_STATUS")).isTrue();
    }

    @Test
    @DisplayName("Raj assigns assessment to candidate")
    void testAssignAssessment() {
        rajToken = loginAsRaj();
        applicationId = createTestApplication();

        // Create assessment first
        Map<String, Object> assessmentRequest = new HashMap<>();
        assessmentRequest.put("orgId", betacorpOrgId);
        assessmentRequest.put("title", "Technical Assessment");
        assessmentRequest.put("description", "Java and Spring Boot assessment");
        assessmentRequest.put("type", "CODING");
        assessmentRequest.put("durationMinutes", 60);
        assessmentRequest.put("passingScore", 70.0);
        assessmentRequest.put("autoGrade", true);
        assessmentRequest.put("questions", createSampleQuestions());

        Response createResponse = apiHelper.post("/assessments", assessmentRequest, rajToken);
        UUID assessmentId = UUID.fromString(createResponse.then().extract().jsonPath().getString("data.id"));

        // Assign to application
        Map<String, Object> assignRequest = new HashMap<>();
        assignRequest.put("assessmentId", assessmentId);
        assignRequest.put("required", true);
        assignRequest.put("deadline", Instant.now().plus(7, ChronoUnit.DAYS).toString());

        Response response = apiHelper.post("/applications/" + applicationId + "/assessments", assignRequest, rajToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true));

        // Verify assessment assignment created
        assertThat(dbHelper.assessmentExists(assessmentId)).isTrue();

        // Verify notification sent to candidate
        UUID candidateAccountId = getCandidateAccountId(applicationId);
        assertThat(dbHelper.notificationExists(candidateAccountId, "ASSESSMENT_ASSIGNED")).isTrue();
    }

    @Test
    @DisplayName("Raj schedules interview")
    void testScheduleInterview() {
        rajToken = loginAsRaj();
        applicationId = createTestApplication();

        Map<String, Object> interviewRequest = new HashMap<>();
        interviewRequest.put("jobApplicationId", applicationId);
        interviewRequest.put("roundNumber", 1);
        interviewRequest.put("type", "VIDEO");
        interviewRequest.put("scheduledAt", Instant.now().plus(3, ChronoUnit.DAYS).toString());
        interviewRequest.put("durationMinutes", 60);
        interviewRequest.put("interviewerId", rajAccountId);

        Response response = apiHelper.post("/applications/" + applicationId + "/interviews", interviewRequest, rajToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("data.id", notNullValue())
                .body("data.joinUrl", notNullValue());

        UUID interviewId = UUID.fromString(response.then().extract().jsonPath().getString("data.id"));

        // Verify interview created
        assertThat(dbHelper.interviewExists(applicationId)).isTrue();

        // Verify InterviewScheduledEvent was published
        // Verify ICS calendar invite sent (mocked)
        // Verify email notification sent (mocked)
    }

    @Test
    @DisplayName("Raj issues offer and hires candidate")
    void testIssueOfferAndHire() {
        rajToken = loginAsRaj();
        applicationId = createTestApplication();

        // Move to OFFERED status
        Map<String, Object> offerRequest = new HashMap<>();
        offerRequest.put("status", "OFFERED");
        offerRequest.put("notes", "Congratulations! We'd like to offer you the position.");

        Response offerResponse = apiHelper.patch("/applications/" + applicationId + "/status", offerRequest, rajToken);
        offerResponse.then().statusCode(200);

        assertThat(dbHelper.getApplicationStatus(applicationId)).isEqualTo("OFFERED");

        // Move to HIRED status
        Map<String, Object> hireRequest = new HashMap<>();
        hireRequest.put("status", "HIRED");
        hireRequest.put("notes", "Candidate accepted offer");

        Response hireResponse = apiHelper.patch("/applications/" + applicationId + "/status", hireRequest, rajToken);
        hireResponse.then().statusCode(200);

        assertThat(dbHelper.getApplicationStatus(applicationId)).isEqualTo("HIRED");

        // Verify notifications sent
        UUID candidateAccountId = getCandidateAccountId(applicationId);
        assertThat(dbHelper.notificationExists(candidateAccountId, "APPLICATION_STATUS")).isTrue();
    }

    @Test
    @DisplayName("Raj views invoices")
    void testViewInvoices() {
        rajToken = loginAsRaj();

        Response response = apiHelper.get("/orgs/" + betacorpOrgId + "/invoices", rajToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Verify invoice generation (triggered by background job)
        // Background job should create invoice when current_period_end <= now()
    }

    @Test
    @DisplayName("Raj cannot invite more users than purchased seats")
    void testSeatEnforcement() {
        rajToken = loginAsRaj();

        // Assume 5 seats purchased, 2 already used (Raj + Priya)
        // Try to invite 4 more users (would exceed limit)
        
        for (int i = 0; i < 4; i++) {
            Map<String, Object> inviteRequest = new HashMap<>();
            inviteRequest.put("email", "user" + i + "@betacorp.com");
            inviteRequest.put("role", "RECRUITER");
            inviteRequest.put("seatConsumed", true);

            Response response = apiHelper.post("/orgs/" + betacorpOrgId + "/invite", inviteRequest, rajToken);
            
            if (i < 3) {
                // First 3 should succeed (2 + 3 = 5 seats)
                response.then().statusCode(200);
            } else {
                // 4th should fail (would be 6 seats > 5 purchased)
                response.then().statusCode(400);
            }
        }

        // Verify final seat count
        assertThat(dbHelper.getSeatsUsed(betacorpOrgId)).isLessThanOrEqualTo(dbHelper.getSeatsPurchased(betacorpOrgId));
    }

    // Helper methods
    private String loginAsRaj() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "raj@betacorp.com");
        loginRequest.put("password", "password123");
        Response response = apiHelper.post("/auth/login", loginRequest);
        return apiHelper.extractToken(response);
    }

    private UUID createTestApplication() {
        // Create a test application for testing
        UUID jobId = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM job_posting WHERE org_id = ? LIMIT 1", UUID.class, betacorpOrgId);
        UUID candidateProfileId = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM candidate_profile WHERE account_id = ? LIMIT 1", UUID.class, TestDataSeeder.ALICE_ACCOUNT_ID);
        
        UUID appId = UUID.randomUUID();
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO job_application (id, job_posting_id, candidate_profile_id, status, applied_at, updated_at)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, appId, jobId, candidateProfileId, "APPLIED");
        return appId;
    }

    private UUID[] getRequiredSkillIds() {
        return new UUID[]{
            getSkillId("Java"),
            getSkillId("Spring Boot")
        };
    }

    private UUID getSkillId(String skillName) {
        return dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM skill WHERE name = ?", UUID.class, skillName);
    }

    private Map<String, Object> createSampleQuestions() {
        Map<String, Object> questions = new HashMap<>();
        questions.put("question1", "What is Spring Boot?");
        questions.put("question2", "Explain dependency injection");
        return questions;
    }

    private UUID getCandidateAccountId(UUID applicationId) {
        return dbHelper.getJdbcTemplate().queryForObject("""
            SELECT cp.account_id 
            FROM job_application ja
            JOIN candidate_profile cp ON ja.candidate_profile_id = cp.id
            WHERE ja.id = ?
            """, UUID.class, applicationId);
    }

    private void mockPaymentWebhook(UUID subscriptionId) {
        // In real test, this would simulate payment provider webhook
        // For now, we'll directly update the subscription status
        dbHelper.getJdbcTemplate().update("""
            UPDATE organization_subscription 
            SET status = 'ACTIVE', current_period_start = CURRENT_TIMESTAMP, 
                current_period_end = CURRENT_TIMESTAMP + INTERVAL '30 days'
            WHERE id = ?
            """, subscriptionId);
    }
}

