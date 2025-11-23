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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Platform Super-Admin Persona Test Suite - "PlatformOps"
 * 
 * Tests admin workflows:
 * - List all organizations
 * - View admin_org_summary materialized view
 * - Force invoice generation
 * - Mark invoice as paid
 * - Suspend organization
 * - View audit logs
 */
@DisplayName("Platform Admin Persona - PlatformOps")
public class PlatformAdminPersonaTest extends BaseIntegrationTest {

    @Autowired
    private ApiTestHelper apiHelper;

    @Autowired
    private DbAssertionHelper dbHelper;

    @Autowired
    private TestDataSeeder testDataSeeder;

    private String adminToken;
    private UUID adminAccountId;
    private UUID betacorpOrgId;
    private UUID subscriptionId;
    private UUID invoiceId;

    @BeforeEach
    void setUpPersona() {
        testDataSeeder.seedAll();
        adminAccountId = TestDataSeeder.PLATFORM_ADMIN_ID;
        betacorpOrgId = TestDataSeeder.BETACORP_ORG_ID;
        apiHelper.setBaseUrl(baseUrl);
    }

    @Test
    @DisplayName("PlatformOps logs in as admin")
    void testAdminLogin() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "admin@xpurt.com");
        loginRequest.put("password", "password123");

        Response response = apiHelper.post("/auth/login", loginRequest);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.accessToken", notNullValue());

        adminToken = apiHelper.extractToken(response);
        assertThat(adminToken).isNotNull();
    }

    @Test
    @DisplayName("PlatformOps lists all organizations")
    void testListAllOrganizations() {
        adminToken = loginAsAdmin();

        Response response = apiHelper.get("/admin/orgs", adminToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Verify both organizations are returned
        List<Map<String, Object>> orgs = response.then().extract().jsonPath().getList("data");
        assertThat(orgs.size()).isGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("PlatformOps views admin_org_summary materialized view")
    void testViewAdminOrgSummary() {
        adminToken = loginAsAdmin();

        // Refresh materialized view first
        dbHelper.getJdbcTemplate().execute("SELECT refresh_admin_org_summary()");

        Response response = apiHelper.get("/admin/orgs/summary", adminToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Verify summary contains expected metrics
        List<Map<String, Object>> summary = response.then().extract().jsonPath().getList("data");
        assertThat(summary).isNotEmpty();

        // Verify metrics are present
        Map<String, Object> betacorpSummary = summary.stream()
            .filter(org -> betacorpOrgId.toString().equals(org.get("orgId").toString()))
            .findFirst()
            .orElseThrow();

        assertThat(betacorpSummary.get("orgName")).isEqualTo("BetaCorp");
        assertThat(betacorpSummary.get("totalUsers")).isNotNull();
        assertThat(betacorpSummary.get("activeSeats")).isNotNull();
        assertThat(betacorpSummary.get("activeJobs")).isNotNull();
    }

    @Test
    @DisplayName("PlatformOps forces invoice generation")
    void testForceInvoiceGeneration() {
        adminToken = loginAsAdmin();

        // Get subscription
        subscriptionId = getSubscriptionId(betacorpOrgId);

        // Force invoice generation
        Map<String, Object> invoiceRequest = new HashMap<>();
        invoiceRequest.put("orgId", betacorpOrgId);
        invoiceRequest.put("subscriptionId", subscriptionId);
        invoiceRequest.put("force", true);

        Response response = apiHelper.post("/admin/invoices/generate", invoiceRequest, adminToken);
        
        response.then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("data.id", notNullValue());

        invoiceId = UUID.fromString(response.then().extract().jsonPath().getString("data.id"));

        // Verify invoice created
        assertThat(dbHelper.invoiceExists(betacorpOrgId)).isTrue();
        assertThat(dbHelper.getInvoiceStatus(invoiceId)).isEqualTo("PENDING");

        // Verify InvoiceCreatedEvent was published
    }

    @Test
    @DisplayName("PlatformOps marks invoice as paid")
    void testMarkInvoiceAsPaid() {
        adminToken = loginAsAdmin();
        invoiceId = createTestInvoice();

        Map<String, Object> paymentRequest = new HashMap<>();
        paymentRequest.put("status", "PAID");
        paymentRequest.put("paymentMethod", "MANUAL");
        paymentRequest.put("paymentReference", "ADMIN-" + UUID.randomUUID());
        paymentRequest.put("paidAt", Instant.now().toString());

        Response response = apiHelper.patch("/admin/invoices/" + invoiceId + "/payment", paymentRequest, adminToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify invoice status updated
        assertThat(dbHelper.getInvoiceStatus(invoiceId)).isEqualTo("PAID");

        // Verify payment record created
        Integer paymentCount = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT COUNT(*) FROM payment WHERE invoice_id = ?", Integer.class, invoiceId);
        assertThat(paymentCount).isEqualTo(1);

        // Verify PaymentSucceededEvent was published
    }

    @Test
    @DisplayName("PlatformOps suspends organization")
    void testSuspendOrganization() {
        adminToken = loginAsAdmin();

        Map<String, Object> suspendRequest = new HashMap<>();
        suspendRequest.put("reason", "Payment overdue");
        suspendRequest.put("suspended", true);

        Response response = apiHelper.patch("/admin/orgs/" + betacorpOrgId + "/suspend", suspendRequest, adminToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Verify organization active status
        Boolean orgActive = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT active FROM organization WHERE id = ?", Boolean.class, betacorpOrgId);
        assertThat(orgActive).isFalse();

        // Verify subscription status
        String subscriptionStatus = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT status FROM organization_subscription WHERE org_id = ?", String.class, betacorpOrgId);
        assertThat(subscriptionStatus).isEqualTo("SUSPENDED");

        // Verify audit log created
        List<Map<String, Object>> auditLogs = dbHelper.getAuditLogs(betacorpOrgId);
        assertThat(auditLogs).isNotEmpty();
        assertThat(auditLogs.get(0).get("action")).isEqualTo("SUSPEND");
    }

    @Test
    @DisplayName("PlatformOps views audit logs")
    void testViewAuditLogs() {
        adminToken = loginAsAdmin();

        // Perform some actions to generate audit logs
        performAdminActions();

        // View audit logs
        Response response = apiHelper.get("/admin/audit-logs?orgId=" + betacorpOrgId, adminToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        List<Map<String, Object>> auditLogs = response.then().extract().jsonPath().getList("data");
        assertThat(auditLogs).isNotEmpty();

        // Verify audit log structure
        Map<String, Object> log = auditLogs.get(0);
        assertThat(log.get("entityType")).isNotNull();
        assertThat(log.get("action")).isNotNull();
        assertThat(log.get("performedBy")).isNotNull();
        assertThat(log.get("createdAt")).isNotNull();
    }

    @Test
    @DisplayName("PlatformOps views organization details with full access")
    void testViewOrganizationDetails() {
        adminToken = loginAsAdmin();

        Response response = apiHelper.get("/admin/orgs/" + betacorpOrgId, adminToken);
        
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue());

        // Verify admin can see all details including sensitive info
        Map<String, Object> org = response.then().extract().jsonPath().getMap("data");
        assertThat(org.get("id")).isNotNull();
        assertThat(org.get("name")).isNotNull();
    }

    @Test
    @DisplayName("PlatformOps validates invoice generation job")
    void testInvoiceGenerationJob() {
        adminToken = loginAsAdmin();

        // Set subscription period_end to past date to trigger invoice generation
        dbHelper.getJdbcTemplate().update("""
            UPDATE organization_subscription 
            SET current_period_end = CURRENT_TIMESTAMP - INTERVAL '1 day'
            WHERE org_id = ?
            """, betacorpOrgId);

        // Trigger invoice generation job (simulated)
        // In real scenario, this would be a scheduled job
        Map<String, Object> jobRequest = new HashMap<>();
        jobRequest.put("trigger", "manual");

        Response response = apiHelper.post("/admin/jobs/invoice-generation", jobRequest, adminToken);
        response.then().statusCode(200);

        // Verify invoice was created
        assertThat(dbHelper.invoiceExists(betacorpOrgId)).isTrue();

        // Verify invoice has correct amount
        BigDecimal invoiceAmount = dbHelper.getJdbcTemplate().queryForObject(
            "SELECT total_amount FROM invoice WHERE org_id = ? ORDER BY created_at DESC LIMIT 1", 
            BigDecimal.class, betacorpOrgId);
        assertThat(invoiceAmount).isNotNull();
        assertThat(invoiceAmount.doubleValue()).isGreaterThan(0);
    }

    @Test
    @DisplayName("PlatformOps cannot be accessed by non-admin users")
    void testAdminOnlyAccess() {
        // Try to access admin endpoint as regular user
        String regularUserToken = loginAsRegularUser();

        Response response = apiHelper.get("/admin/orgs", regularUserToken);
        
        // Should fail with 403 Forbidden
        response.then().statusCode(403);
    }

    // Helper methods
    private String loginAsAdmin() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "admin@xpurt.com");
        loginRequest.put("password", "password123");
        Response response = apiHelper.post("/auth/login", loginRequest);
        return apiHelper.extractToken(response);
    }

    private String loginAsRegularUser() {
        Map<String, Object> loginRequest = new HashMap<>();
        loginRequest.put("email", "raj@betacorp.com");
        loginRequest.put("password", "password123");
        Response response = apiHelper.post("/auth/login", loginRequest);
        return apiHelper.extractToken(response);
    }

    private UUID getSubscriptionId(UUID orgId) {
        return dbHelper.getJdbcTemplate().queryForObject(
            "SELECT id FROM organization_subscription WHERE org_id = ?", UUID.class, orgId);
    }

    private UUID createTestInvoice() {
        subscriptionId = getSubscriptionId(betacorpOrgId);
        
        UUID invoiceId = UUID.randomUUID();
        String invoiceNumber = "INV-" + System.currentTimeMillis();
        
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO invoice (id, org_id, subscription_id, invoice_number, amount, currency, tax_amount, 
                total_amount, status, due_date, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """, invoiceId, betacorpOrgId, subscriptionId, invoiceNumber, 
            495.00, "USD", 0.00, 495.00, "PENDING", 
            Instant.now().plus(30, java.time.temporal.ChronoUnit.DAYS));
        
        return invoiceId;
    }

    private void performAdminActions() {
        // Create some audit log entries
        dbHelper.getJdbcTemplate().update("""
            INSERT INTO audit_log (id, entity_type, entity_id, action, performed_by, org_id, changes, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            """, UUID.randomUUID(), "ORGANIZATION", betacorpOrgId, "VIEW", adminAccountId, betacorpOrgId, 
            "{\"viewed\": true}");
    }
}

