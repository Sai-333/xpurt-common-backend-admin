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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * HR User Persona Test Suite - "Priya"
 * 
 * Tests HR user workflows:
 * - Accept invite
 * - Manage job applicants (move statuses)
 * - Provide feedback
 * - View candidate details (respect RBAC)
 * - Cannot access owner-only endpoints
 */
@DisplayName("HR User Persona - Priya")
public class HRUserPersonaTest extends BaseIntegrationTest {

    @Autowired
    private ApiTestHelper apiHelper;

    @Autowired
    private DbAssertionHelper dbHelper;

    @Autowired
    private TestDataSeeder testDataSeeder;

    private String priyaToken;
    private UUID priyaAccountId;
    private UUID betacorpOrgId;
    private UUID jobId;
    private UUID applicationId;
    private String inviteToken;

    @BeforeEach
    void setUpPersona() {
        testDataSeeder.seedAll();
        priyaAccountId = TestDataSeeder.PRIYA_ACCOUNT_ID;
        betacorpOrgId = TestDataSeeder.BETACORP_ORG_ID;
        apiHelper.setBaseUrl(baseUrl);
        
        // Create invite for Priya
        inviteToken = createInviteForPriya();
    }

    @Test
    @DisplayName("Priya accepts organization invite")
    void testAcceptInvite() {
        // Validate invite token first
        Response validateResponse = apiHelper.get("/auth/invite/validate?token=" + inviteToken);
        validateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.valid", equalTo(true));

        // Accept invite
        Map<String, Object> acceptRequest = new HashMap<>();
        acceptRequest.put("token", inviteToken);
        acceptRequest.put("password", "PriyaSecure123!");

        Response response = apiHelper.post("/auth/invite/accept", acceptRequest);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.accessToken", notNullValue());

        priyaToken = apiHelper.extractToken(response);

        // Verify org_user record updated
        assertThat(dbHelper.orgUserExists(betacorpOrgId, priyaAccountId)).isTrue();
        assertThat(dbHelper.orgUserHasRole(betacorpOrgId, priyaAccountId, "HR_MANAGER")).isTrue();
        assertThat(dbHelper.orgUserSeatConsumed(betacorpOrgId, priyaAccountId)).isTrue();

        // Verify invite token is now invalid (single-use)
        Response validateAgainResponse = apiHelper.get("/auth/invite/validate?token=" + inviteToken);
        validateAgainResponse.then()
                .statusCode(200)
                .body("data.valid", equalTo(false));
    }

    @Test
    @DisplayName("Priya logs in and views job applicants")
    void testViewJobApplicants() {
        priyaToken = loginAsPriya();
        jobId = getFirstJobId();

        Response response = apiHelper.get("/orgs/" + betacorpOrgId + "/jobs/" + jobId + "/applications", priyaToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Verify RBAC - Priya can access this endpoint as HR_MANAGER
    }

    @Test
    @DisplayName("Priya updates application status")
    void testUpdateApplicationStatus() {
        priyaToken = loginAsPriya();
        applicationId = createTestApplication();

        // Move to SCREENING
        Map<String, Object> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "SCREENING");
        statusUpdate.put("notes", "Initial screening passed");

        Response response = apiHelper.patch("/applications/" + applicationId + "/status", statusUpdate, priyaToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        assertThat(dbHelper.getApplicationStatus(applicationId)).isEqualTo("SCREENING");

        // Move to SHORTLISTED
        statusUpdate.put("status", "SHORTLISTED");
        Response shortlistResponse = apiHelper.patch("/applications/" + applicationId + "/status", statusUpdate, priyaToken);
        shortlistResponse.then().statusCode(200);

        assertThat(dbHelper.getApplicationStatus(applicationId)).isEqualTo("SHORTLISTED");
    }

    @Test
    @DisplayName("Priya provides interview feedback")
    void testProvideFeedback() {
        priyaToken = loginAsPriya();
        applicationId = createTestApplication();

        // Create interview first
        UUID interviewId = createInterview(applicationId);

        // Submit feedback
        Map<String, Object> feedbackRequest = new HashMap<>();
        feedbackRequest.put("interviewerId", priyaAccountId);
        feedbackRequest.put("overallRating", 4);
        feedbackRequest.put("technicalRating", 4);
        feedbackRequest.put("communicationRating", 5);
        feedbackRequest.put("culturalFitRating", 4);
        feedbackRequest.put("strengths", "Strong technical skills, good communication");
        feedbackRequest.put("weaknesses", "Could improve on system design");
        feedbackRequest.put("recommendation", "HIRE");
        feedbackRequest.put("comments", "Excellent candidate, recommend for next round");

        Response response = apiHelper.post("/interviews/" + interviewId + "/feedback", feedbackRequest, priyaToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true));

        // Verify feedback created in DB
        Integer feedbackCount = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT COUNT(*) FROM feedback WHERE interview_id = ?", Integer.class, interviewId);
        assertThat(feedbackCount).isEqualTo(1);
    }

    @Test
    @DisplayName("Priya views candidate details")
    void testViewCandidateDetails() {
        priyaToken = loginAsPriya();
        applicationId = createTestApplication();

        // Get candidate profile ID from application
        UUID candidateProfileId = dbHelper.getJdbcTemplate().queryForObject("""
            SELECT candidate_profile_id FROM job_application WHERE id = ?
            """, UUID.class, applicationId);

        UUID candidateAccountId = dbHelper.getJdbcTemplate().queryForObject("""
            SELECT account_id FROM candidate_profile WHERE id = ?
            """, UUID.class, candidateProfileId);

        // View candidate profile
        Response response = apiHelper.get("/candidates/" + candidateAccountId, priyaToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Verify RBAC - HR_MANAGER can view candidate details
    }

    @Test
    @DisplayName("Priya cannot access owner-only endpoints")
    void testRBACEnforcement() {
        priyaToken = loginAsPriya();

        // Try to create subscription (owner-only)
        Map<String, Object> subscriptionRequest = new HashMap<>();
        subscriptionRequest.put("planId", UUID.randomUUID());
        subscriptionRequest.put("seatsPurchased", 10);

        Response response = apiHelper.post("/orgs/" + betacorpOrgId + "/subscription", subscriptionRequest, priyaToken);
        
        // Should fail with 403 Forbidden
        response.then().statusCode(403);

        // Try to delete organization (owner-only)
        Response deleteResponse = apiHelper.delete("/orgs/" + betacorpOrgId, priyaToken);
        deleteResponse.then().statusCode(403);

        // Try to change subscription plan (owner-only)
        Map<String, Object> updateRequest = new HashMap<>();
        updateRequest.put("planId", UUID.randomUUID());
        Response updateResponse = apiHelper.put("/orgs/" + betacorpOrgId + "/subscription", updateRequest, priyaToken);
        updateResponse.then().statusCode(403);
    }

    @Test
    @DisplayName("Priya can manage applications but not delete jobs")
    void testSelectiveRBAC() {
        priyaToken = loginAsPriya();
        jobId = getFirstJobId();

        // Priya can update application status
        applicationId = createTestApplication();
        Map<String, Object> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "REJECTED");
        statusUpdate.put("notes", "Not a good fit");

        Response updateResponse = apiHelper.patch("/applications/" + applicationId + "/status", statusUpdate, priyaToken);
        updateResponse.then().statusCode(200);

        // Priya cannot delete job posting (owner/admin only)
        Response deleteResponse = apiHelper.delete("/jobs/" + jobId, priyaToken);
        deleteResponse.then().statusCode(403);
    }

    @Test
    @DisplayName("Priya cannot invite users (owner/admin only)")
    void testCannotInviteUsers() {
        priyaToken = loginAsPriya();

        Map<String, Object> inviteRequest = new HashMap<>();
        inviteRequest.put("email", "newuser@betacorp.com");
        inviteRequest.put("role", "RECRUITER");

        Response response = apiHelper.post("/orgs/" + betacorpOrgId + "/invite", inviteRequest, priyaToken);
        
        // Should fail - only OWNER/ADMIN can invite
        response.then().statusCode(403);
    }

    // Helper methods
    private String loginAsPriya() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "priya@betacorp.com");
        loginRequest.put("password", "PriyaSecure123!");
        Response response = apiHelper.post("/auth/login", loginRequest);
        return apiHelper.extractToken(response);
    }

    private String createInviteForPriya() {
        // Create invite via DB (simulating owner action)
        String token = UUID.randomUUID().toString();
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO org_user (id, org_id, account_id, role, invite_token, invite_token_expires_at, seat_consumed, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, UUID.randomUUID(), betacorpOrgId, priyaAccountId, "HR_MANAGER", 
            token, java.time.Instant.now().plus(7, java.time.temporal.ChronoUnit.DAYS), true);
        return token;
    }

    private UUID getFirstJobId() {
        return dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM job_posting WHERE org_id = ? LIMIT 1", UUID.class, betacorpOrgId);
    }

    private UUID createTestApplication() {
        UUID jobId = getFirstJobId();
        UUID candidateProfileId = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM candidate_profile WHERE account_id = ? LIMIT 1", UUID.class, TestDataSeeder.ALICE_ACCOUNT_ID);
        
        UUID appId = UUID.randomUUID();
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO job_application (id, job_posting_id, candidate_profile_id, status, applied_at, updated_at)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, appId, jobId, candidateProfileId, "APPLIED");
        return appId;
    }

    private UUID createInterview(UUID applicationId) {
        UUID interviewId = UUID.randomUUID();
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO interview (id, job_application_id, round_number, type, scheduled_at, duration_minutes, 
                interviewer_id, status, created_by, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, interviewId, applicationId, 1, "VIDEO", 
            java.time.Instant.now().plus(3, java.time.temporal.ChronoUnit.DAYS), 60, 
            priyaAccountId, "SCHEDULED", priyaAccountId);
        return interviewId;
    }
}

