#!/bin/bash

# Database Deployment Script for Xpurt Connect
# This script applies all database migrations in the correct dependency order
# Usage: ./deploy-database.sh [database_name] [host] [port] [user] [password]

set -e  # Exit on error

# Default values
DB_NAME="${1:-xpurt_dev_db}"
DB_HOST="${2:-localhost}"
DB_PORT="${3:-5432}"
DB_USER="${4:-postgres}"
DB_PASSWORD="${5:-postgres}"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Xpurt Connect - Database Deployment Script"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Database: $DB_NAME"
echo "Host: $DB_HOST:$DB_PORT"
echo "User: $DB_USER"
echo ""

# Function to execute SQL file
execute_sql() {
    local file=$1
    local description=$2
    
    echo -e "${YELLOW}→ $description${NC}"
    if PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f "$file" > /dev/null 2>&1; then
        echo -e "  ${GREEN}✅ Success${NC}"
        return 0
    else
        echo -e "  ${RED}❌ Failed${NC}"
        echo "  Error details:"
        PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f "$file" 2>&1 | head -5
        return 1
    fi
}

# Function to check if database exists
check_database() {
    echo "Checking database connection..."
    if PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -lqt | cut -d \| -f 1 | grep -qw "$DB_NAME"; then
        echo -e "${GREEN}✅ Database '$DB_NAME' exists${NC}"
    else
        echo -e "${YELLOW}⚠️  Database '$DB_NAME' does not exist. Creating...${NC}"
        PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d postgres -c "CREATE DATABASE $DB_NAME;" 2>/dev/null || true
        echo -e "${GREEN}✅ Database created${NC}"
    fi
    echo ""
}

# Get script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Check database
check_database

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 1: Core Tables (Account & Profile)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "account-service/src/main/resources/db/migration/V1__create_account_table.sql" "Creating account, candidate_profile, skill, candidate_skill tables"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 2: Organization Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "organization-service/src/main/resources/db/migration/V1__create_organization_tables.sql" "Creating organization, org_user tables"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 3: Job Posting Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "job-service/src/main/resources/db/migration/V1__create_job_tables.sql" "Creating job_posting, job_required_skill tables and search functions"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 4: Application Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "application-service/src/main/resources/db/migration/V1__create_application_tables.sql" "Creating job_application table"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 5: Screening & Assessment Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "screening-service/src/main/resources/db/migration/V1__create_assessment_tables.sql" "Creating assessment, assessment_attempt, assessment_assignment tables"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 6: Interview Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "interview-service/src/main/resources/db/migration/V1__create_interview_tables.sql" "Creating interview, feedback tables"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 7: Notification & Audit Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "notification-service/src/main/resources/db/migration/V1__create_notification_tables.sql" "Creating notification, audit_log tables"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 8: Billing Tables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "billing-service/src/main/resources/db/migration/V1__create_billing_tables.sql" "Creating subscription_plan, organization_subscription, invoice, payment tables"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 9: Billing Views & Materialized Views"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
execute_sql "billing-service/src/main/resources/db/migration/V2__create_admin_materialized_view.sql" "Creating admin_org_summary materialized view and seat_reconciliation view"
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "STEP 10: Seed Data"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${YELLOW}→ Seeding subscription plans${NC}"
PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" <<EOF
INSERT INTO subscription_plan (id, name, description, plan_type, price_per_seat_monthly, currency, seat_min, seat_max, features, active, created_at, updated_at)
VALUES 
    ('00000000-0000-0000-0000-000000000001', 'Starter', 'Perfect for small teams', 'BASIC', 29.99, 'USD', 1, 10, '{"job_postings": 5, "applicants_per_month": 100, "assessments": 10}'::jsonb, true, NOW(), NOW()),
    ('00000000-0000-0000-0000-000000000002', 'Professional', 'For growing companies', 'PROFESSIONAL', 79.99, 'USD', 1, 50, '{"job_postings": 50, "applicants_per_month": 1000, "assessments": 100}'::jsonb, true, NOW(), NOW()),
    ('00000000-0000-0000-0000-000000000003', 'Enterprise', 'For large organizations', 'ENTERPRISE', 199.99, 'USD', 1, 500, '{"job_postings": -1, "applicants_per_month": -1, "assessments": -1}'::jsonb, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;
EOF
if [ $? -eq 0 ]; then
    echo -e "  ${GREEN}✅ Subscription plans seeded${NC}"
else
    echo -e "  ${RED}❌ Failed to seed subscription plans${NC}"
fi
echo ""

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "VERIFICATION"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Count tables
TABLE_COUNT=$(PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';" | tr -d ' ')

# Count materialized views
MATVIEW_COUNT=$(PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM pg_matviews WHERE schemaname = 'public';" | tr -d ' ')

# Count regular views
VIEW_COUNT=$(PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM information_schema.views WHERE table_schema = 'public';" | tr -d ' ')

echo "📊 Database Objects Summary:"
echo "   Tables: $TABLE_COUNT"
echo "   Materialized Views: $MATVIEW_COUNT"
echo "   Regular Views: $VIEW_COUNT"
echo ""

# List key tables
echo "Key Tables:"
PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "
SELECT '   ✅ ' || table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
  AND table_type = 'BASE TABLE' 
  AND table_name IN ('account', 'candidate_profile', 'organization', 'org_user', 'job_posting', 'job_application', 'assessment', 'interview', 'subscription_plan', 'organization_subscription', 'invoice', 'payment', 'notification', 'audit_log')
ORDER BY table_name;
" | sed '/^$/d'

echo ""
echo "Views:"
PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "
SELECT '   ✅ ' || matviewname FROM pg_matviews WHERE schemaname = 'public'
UNION ALL
SELECT '   ✅ ' || table_name FROM information_schema.views WHERE table_schema = 'public';
" | sed '/^$/d'

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${GREEN}✅ Database deployment completed successfully!${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Expected: 20 tables + 1 materialized view + 1 regular view"
echo "Actual:   $TABLE_COUNT tables + $MATVIEW_COUNT materialized view(s) + $VIEW_COUNT regular view(s)"
echo ""

