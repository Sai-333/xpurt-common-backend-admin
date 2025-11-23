package com.xpurt.integration.persona;

import com.xpurt.integration.base.BaseIntegrationTest;
import com.xpurt.integration.util.ApiTestHelper;
import com.xpurt.integration.util.DbAssertionHelper;
import com.xpurt.integration.util.EventVerificationHelper;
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
 * Candidate Persona Test Suite - "Alice"
 * 
 * Tests the complete candidate journey:
 * - Sign up and email verification (mock)
 * - Create/update profile
 * - Upload resume (S3 mock)
 * - Add skills
 * - Search jobs
 * - Apply to job
 * - Take assessment
 * - Receive interview invite
 * - Read feedback
 * - View notifications
 */
@DisplayName("Candidate Persona - Alice")
public class CandidatePersonaTest extends BaseIntegrationTest {

    @Autowired
    private ApiTestHelper apiHelper;

    @Autowired
    private DbAssertionHelper dbHelper;

    @Autowired
    private EventVerificationHelper eventHelper;

    @Autowired
    private TestDataSeeder testDataSeeder;

    private String aliceToken;
    private UUID aliceAccountId;
    private UUID aliceProfileId;
    private UUID jobId;
    private UUID applicationId;

    @BeforeEach
    void setUpPersona() {
        testDataSeeder.seedAll();
        aliceAccountId = TestDataSeeder.ALICE_ACCOUNT_ID;
        apiHelper.setBaseUrl(baseUrl);
        
        // Alice signs up (already seeded, but we'll test the flow)
        // In real scenario, this would be a fresh registration
    }

    @Test
    @DisplayName("Alice signs up and verifies email")
    void testSignUpAndEmailVerification() {
        // Register new candidate
        Map<String, Object> registerRequest = new HashMap<>();
        registerRequest.put("email", "alice.new@example.com");
        registerRequest.put("password", "SecurePass123!");
        registerRequest.put("type", "CANDIDATE");

        Response response = apiHelper.post("/auth/register", registerRequest);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("data.accessToken", notNullValue())
                .body("data.refreshToken", notNullValue());

        String token = apiHelper.extractToken(response);
        assertThat(token).isNotNull();

        // Verify account created in DB
        UUID newAccountId = UUID.fromString(response.then().extract().jsonPath().getString("data.accountId"));
        assertThat(dbHelper.accountExists(newAccountId)).isTrue();
        assertThat(dbHelper.accountIsActive(newAccountId)).isTrue();

        // Email verification would be mocked - in real flow, email service sends verification link
        // For test, we assume email is verified (or mock the verification endpoint)
    }

    @Test
    @DisplayName("Alice logs in")
    void testLogin() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "alice@example.com");
        loginRequest.put("password", "password123"); // Note: seeded password hash is dummy

        Response response = apiHelper.post("/auth/login", loginRequest);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.accessToken", notNullValue());

        aliceToken = apiHelper.extractToken(response);
        assertThat(aliceToken).isNotNull();
    }

    @Test
    @DisplayName("Alice creates/updates her profile")
    void testCreateUpdateProfile() {
        // Login first
        aliceToken = loginAsAlice();

        // Get existing profile or create new one
        // Assuming endpoint: GET /candidates/{accountId}/profile
        Response getProfileResponse = apiHelper.get("/candidates/" + aliceAccountId + "/profile", aliceToken);
        
        // Update profile
        Map<String, Object> profileUpdate = new HashMap<>();
        profileUpdate.put("firstName", "Alice");
        profileUpdate.put("lastName", "Johnson");
        profileUpdate.put("location", "San Francisco, CA");
        profileUpdate.put("remotePreference", "HYBRID");
        profileUpdate.put("salaryMin", 90000);
        profileUpdate.put("salaryMax", 130000);
        profileUpdate.put("bio", "Experienced software engineer looking for new opportunities");

        Response updateResponse = apiHelper.put("/candidates/" + aliceAccountId + "/profile", profileUpdate, aliceToken);
        
        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify profile updated in DB
        assertThat(dbHelper.candidateProfileExists(aliceAccountId)).isTrue();
    }

    @Test
    @DisplayName("Alice uploads resume")
    void testUploadResume() {
        aliceToken = loginAsAlice();

        // Mock file upload - in real scenario, this would be multipart/form-data
        // For test, we'll simulate with a resume URL or presigned URL
        Map<String, Object> resumeRequest = new HashMap<>();
        resumeRequest.put("resumeUrl", "s3://bucket/resumes/alice-resume.pdf");
        resumeRequest.put("resumeParsed", Map.of(
            "skills", new String[]{"Java", "Spring Boot", "PostgreSQL"},
            "experience", 5,
            "education", "BS Computer Science"
        ));

        Response response = apiHelper.post("/candidates/" + aliceAccountId + "/resume", resumeRequest, aliceToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify resume stored (check DB for resume_url and resume_parsed)
        // In real test, verify S3/MinIO mock was called
    }

    @Test
    @DisplayName("Alice adds skills to her profile")
    void testAddSkills() {
        aliceToken = loginAsAlice();
        aliceProfileId = getAliceProfileId();

        // Get available skills
        Response skillsResponse = apiHelper.get("/skills", aliceToken);
        skillsResponse.then().statusCode(200);

        // Add skills to profile
        Map<String, Object> addSkillsRequest = new HashMap<>();
        addSkillsRequest.put("skillIds", new UUID[]{
            getSkillId("Java"),
            getSkillId("Spring Boot"),
            getSkillId("PostgreSQL"),
            getSkillId("Kafka")
        });
        addSkillsRequest.put("proficiencyLevel", "ADVANCED");
        addSkillsRequest.put("yearsOfExperience", 5);

        Response response = apiHelper.post("/candidates/" + aliceAccountId + "/skills", addSkillsRequest, aliceToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify skills added in DB
        // Check candidate_skill table
    }

    @Test
    @DisplayName("Alice searches for jobs")
    void testSearchJobs() {
        aliceToken = loginAsAlice();

        // Search jobs with filters
        Map<String, Object> searchParams = new HashMap<>();
        searchParams.put("query", "Java Developer");
        searchParams.put("location", "San Francisco");
        searchParams.put("remoteType", "HYBRID");
        searchParams.put("page", 0);
        searchParams.put("size", 10);

        Response response = apiHelper.get("/jobs", searchParams, aliceToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.content", notNullValue());

        // Verify search results contain published jobs
        // Verify full-text search is working
    }

    @Test
    @DisplayName("Alice applies to a job")
    void testApplyToJob() {
        aliceToken = loginAsAlice();
        aliceProfileId = getAliceProfileId();
        jobId = getFirstPublishedJobId();

        Map<String, Object> applicationRequest = new HashMap<>();
        applicationRequest.put("coverLetter", "I am very interested in this position...");
        applicationRequest.put("resumeUrl", "s3://bucket/resumes/alice-resume.pdf");

        Response response = apiHelper.post("/applications/jobs/" + jobId + "/apply", applicationRequest, aliceToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true));

        // Extract application ID
        applicationId = UUID.fromString(response.then().extract().jsonPath().getString("data.id"));

        // Verify application created in DB
        assertThat(dbHelper.applicationExists(jobId, aliceProfileId)).isTrue();
        assertThat(dbHelper.getApplicationStatus(applicationId)).isEqualTo("APPLIED");

        // Verify ApplicationSubmittedEvent was published
        // (verify via DB state changes or event queue)
    }

    @Test
    @DisplayName("Alice takes an assessment")
    void testTakeAssessment() {
        aliceToken = loginAsAlice();
        applicationId = createApplicationForAlice();

        // Get assigned assessment
        Response assessmentResponse = apiHelper.get("/applications/" + applicationId + "/assessments", aliceToken);
        assessmentResponse.then().statusCode(200);

        UUID assessmentId = UUID.fromString(assessmentResponse.then().extract().jsonPath().getString("data[0].id"));

        // Start assessment attempt
        Map<String, Object> startAttemptRequest = new HashMap<>();
        Response startResponse = apiHelper.post("/assessments/" + assessmentId + "/attempts", startAttemptRequest, aliceToken);
        UUID attemptId = UUID.fromString(startResponse.then().extract().jsonPath().getString("data.id"));

        // Submit answers
        Map<String, Object> submitRequest = new HashMap<>();
        submitRequest.put("answers", Map.of(
            "question1", "Answer 1",
            "question2", "Answer 2"
        ));

        Response submitResponse = apiHelper.post("/assessments/" + assessmentId + "/attempts/" + attemptId + "/submit", 
            submitRequest, aliceToken);
        
        submitResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify assessment attempt created and graded
        assertThat(dbHelper.assessmentAttemptExists(assessmentId, applicationId)).isTrue();

        // Verify AssessmentCompletedEvent was published
    }

    @Test
    @DisplayName("Alice receives interview invite and views it")
    void testReceiveInterviewInvite() {
        aliceToken = loginAsAlice();
        applicationId = createApplicationForAlice();

        // Interview would be scheduled by employer
        // Alice views her interviews
        Response response = apiHelper.get("/interviews/my", aliceToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify interview exists in DB
        assertThat(dbHelper.interviewExists(applicationId)).isTrue();

        // Verify notification was created
        assertThat(dbHelper.notificationExists(aliceAccountId, "INTERVIEW_SCHEDULED")).isTrue();
    }

    @Test
    @DisplayName("Alice reads feedback after interview")
    void testReadFeedback() {
        aliceToken = loginAsAlice();
        applicationId = createApplicationForAlice();

        // Get interview feedback
        Response response = apiHelper.get("/interviews/my", aliceToken);
        UUID interviewId = UUID.fromString(response.then().extract().jsonPath().getString("data[0].id"));

        Response feedbackResponse = apiHelper.get("/interviews/" + interviewId + "/feedback", aliceToken);
        
        feedbackResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());
    }

    @Test
    @DisplayName("Alice views her notifications")
    void testViewNotifications() {
        aliceToken = loginAsAlice();

        Response response = apiHelper.get("/notifications", aliceToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Mark notification as read
        UUID notificationId = UUID.fromString(response.then().extract().jsonPath().getString("data[0].id"));
        Response markReadResponse = apiHelper.patch("/notifications/" + notificationId + "/read", 
            Map.of("read", true), aliceToken);
        
        markReadResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    // Helper methods
    private String loginAsAlice() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "alice@example.com");
        loginRequest.put("password", "password123");
        Response response = apiHelper.post("/auth/login", loginRequest);
        return apiHelper.extractToken(response);
    }

    private UUID getAliceProfileId() {
        return dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM candidate_profile WHERE account_id = ?", UUID.class, aliceAccountId);
    }

    private UUID getSkillId(String skillName) {
        return dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM skill WHERE name = ?", UUID.class, skillName);
    }

    private UUID getFirstPublishedJobId() {
        return dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM job_posting WHERE status = 'PUBLISHED' LIMIT 1", UUID.class);
    }

    private UUID createApplicationForAlice() {
        aliceProfileId = getAliceProfileId();
        jobId = getFirstPublishedJobId();
        
        // Create application via DB for test setup
        UUID appId = UUID.randomUUID();
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO job_application (id, job_posting_id, candidate_profile_id, status, applied_at, updated_at)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, appId, jobId, aliceProfileId, "APPLIED");
        return appId;
    }
}

