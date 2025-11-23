package com.xpurt.integration.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Helper utility for database assertions in tests.
 */
@Component
public class DbAssertionHelper {

    private final JdbcTemplate jdbcTemplate;

    public DbAssertionHelper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean accountExists(UUID accountId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM account WHERE id = ?", Integer.class, accountId);
        return count != null && count > 0;
    }

    public boolean accountIsActive(UUID accountId) {
        Boolean active = jdbcTemplate.queryForObject(
            "SELECT active FROM account WHERE id = ?", Boolean.class, accountId);
        return Boolean.TRUE.equals(active);
    }

    public boolean candidateProfileExists(UUID accountId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM candidate_profile WHERE account_id = ?", Integer.class, accountId);
        return count != null && count > 0;
    }

    public boolean organizationExists(UUID orgId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM organization WHERE id = ?", Integer.class, orgId);
        return count != null && count > 0;
    }

    public boolean orgUserExists(UUID orgId, UUID accountId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM org_user WHERE org_id = ? AND account_id = ?", 
            Integer.class, orgId, accountId);
        return count != null && count > 0;
    }

    public boolean orgUserHasRole(UUID orgId, UUID accountId, String role) {
        String actualRole = jdbcTemplate.queryForObject(
            "SELECT role FROM org_user WHERE org_id = ? AND account_id = ?", 
            String.class, orgId, accountId);
        return role.equals(actualRole);
    }

    public boolean orgUserSeatConsumed(UUID orgId, UUID accountId) {
        Boolean seatConsumed = jdbcTemplate.queryForObject(
            "SELECT seat_consumed FROM org_user WHERE org_id = ? AND account_id = ?", 
            Boolean.class, orgId, accountId);
        return Boolean.TRUE.equals(seatConsumed);
    }

    public int getSeatsUsed(UUID orgId) {
        Integer seatsUsed = jdbcTemplate.queryForObject(
            "SELECT seats_used FROM organization_subscription WHERE org_id = ?", 
            Integer.class, orgId);
        return seatsUsed != null ? seatsUsed : 0;
    }

    public int getSeatsPurchased(UUID orgId) {
        Integer seatsPurchased = jdbcTemplate.queryForObject(
            "SELECT seats_purchased FROM organization_subscription WHERE org_id = ?", 
            Integer.class, orgId);
        return seatsPurchased != null ? seatsPurchased : 0;
    }

    public boolean jobExists(UUID jobId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM job_posting WHERE id = ?", Integer.class, jobId);
        return count != null && count > 0;
    }

    public String getJobStatus(UUID jobId) {
        return jdbcTemplate.queryForObject(
            "SELECT status FROM job_posting WHERE id = ?", String.class, jobId);
    }

    public boolean applicationExists(UUID jobId, UUID candidateProfileId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM job_application WHERE job_posting_id = ? AND candidate_profile_id = ?", 
            Integer.class, jobId, candidateProfileId);
        return count != null && count > 0;
    }

    public String getApplicationStatus(UUID applicationId) {
        return jdbcTemplate.queryForObject(
            "SELECT status FROM job_application WHERE id = ?", String.class, applicationId);
    }

    public boolean assessmentExists(UUID assessmentId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM assessment WHERE id = ?", Integer.class, assessmentId);
        return count != null && count > 0;
    }

    public boolean assessmentAttemptExists(UUID assessmentId, UUID applicationId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM assessment_attempt WHERE assessment_id = ? AND job_application_id = ?", 
            Integer.class, assessmentId, applicationId);
        return count != null && count > 0;
    }

    public boolean interviewExists(UUID applicationId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM interview WHERE job_application_id = ?", Integer.class, applicationId);
        return count != null && count > 0;
    }

    public boolean invoiceExists(UUID orgId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM invoice WHERE org_id = ?", Integer.class, orgId);
        return count != null && count > 0;
    }

    public String getInvoiceStatus(UUID invoiceId) {
        return jdbcTemplate.queryForObject(
            "SELECT status FROM invoice WHERE id = ?", String.class, invoiceId);
    }

    public boolean notificationExists(UUID accountId, String type) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM notification WHERE account_id = ? AND type = ?", 
            Integer.class, accountId, type);
        return count != null && count > 0;
    }

    public List<Map<String, Object>> getAuditLogs(UUID orgId) {
        return jdbcTemplate.queryForList(
            "SELECT * FROM audit_log WHERE org_id = ? ORDER BY created_at DESC", orgId);
    }

    public int countPublishedJobs(UUID orgId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM job_posting WHERE org_id = ? AND status = 'PUBLISHED'", 
            Integer.class, orgId);
        return count != null ? count : 0;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }
}

