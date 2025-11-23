-- Materialized view for admin dashboard (org-level aggregated metrics)
DROP MATERIALIZED VIEW IF EXISTS admin_org_summary CASCADE;
CREATE MATERIALIZED VIEW admin_org_summary AS
SELECT 
    o.id AS org_id,
    o.name AS org_name,
    o.domain,
    o.industry,
    o.size,
    o.active AS org_active,
    os.plan_id,
    sp.name AS plan_name,
    os.seats_purchased,
    os.seats_used,
    os.status AS subscription_status,
    os.current_period_start,
    os.current_period_end,
    COUNT(DISTINCT ou.account_id) AS total_users,
    COUNT(DISTINCT CASE WHEN ou.seat_consumed = true THEN ou.account_id END) AS active_seats,
    COUNT(DISTINCT jp.id) FILTER (WHERE jp.status = 'PUBLISHED') AS active_jobs,
    COUNT(DISTINCT ja.id) AS total_applications_received,
    COUNT(DISTINCT i.id) FILTER (WHERE i.status = 'COMPLETED') AS interviews_completed,
    COALESCE(SUM(inv.amount) FILTER (WHERE inv.status = 'PAID'), 0) AS total_revenue,
    COALESCE(SUM(inv.amount) FILTER (WHERE inv.status = 'PENDING'), 0) AS outstanding_invoices,
    MAX(audit.created_at) AS last_activity_at,
    o.created_at AS org_created_at
FROM organization o
LEFT JOIN organization_subscription os ON o.id = os.org_id
LEFT JOIN subscription_plan sp ON os.plan_id = sp.id
LEFT JOIN org_user ou ON o.id = ou.org_id
LEFT JOIN job_posting jp ON o.id = jp.org_id
LEFT JOIN job_application ja ON jp.id = ja.job_posting_id
LEFT JOIN interview i ON ja.id = i.job_application_id
LEFT JOIN invoice inv ON o.id = inv.org_id
LEFT JOIN audit_log audit ON o.id = audit.org_id
GROUP BY o.id, o.name, o.domain, o.industry, o.size, o.active, 
         os.plan_id, sp.name, os.seats_purchased, os.seats_used, 
         os.status, os.current_period_start, os.current_period_end, o.created_at;

CREATE UNIQUE INDEX idx_admin_org_summary_org_id ON admin_org_summary(org_id);
CREATE INDEX idx_admin_org_summary_subscription_status ON admin_org_summary(subscription_status);
CREATE INDEX idx_admin_org_summary_org_active ON admin_org_summary(org_active);

-- Function to refresh the materialized view
CREATE OR REPLACE FUNCTION refresh_admin_org_summary() RETURNS void AS $$
BEGIN
    REFRESH MATERIALIZED VIEW CONCURRENTLY admin_org_summary;
END;
$$ LANGUAGE plpgsql;

-- Sample SQL for seat reconciliation
-- This query helps identify discrepancies between seats_purchased and actual seat_consumed count
CREATE OR REPLACE VIEW seat_reconciliation AS
SELECT 
    os.org_id,
    o.name AS org_name,
    os.seats_purchased,
    COUNT(DISTINCT ou.account_id) FILTER (WHERE ou.seat_consumed = true) AS seats_actually_used,
    os.seats_purchased - COUNT(DISTINCT ou.account_id) FILTER (WHERE ou.seat_consumed = true) AS seat_difference,
    CASE 
        WHEN os.seats_purchased < COUNT(DISTINCT ou.account_id) FILTER (WHERE ou.seat_consumed = true) 
        THEN 'OVER_LIMIT'
        WHEN os.seats_purchased > COUNT(DISTINCT ou.account_id) FILTER (WHERE ou.seat_consumed = true) 
        THEN 'UNDER_UTILIZED'
        ELSE 'BALANCED'
    END AS reconciliation_status
FROM organization_subscription os
JOIN organization o ON os.org_id = o.id
LEFT JOIN org_user ou ON os.org_id = ou.org_id
WHERE os.status = 'ACTIVE'
GROUP BY os.org_id, o.name, os.seats_purchased;

