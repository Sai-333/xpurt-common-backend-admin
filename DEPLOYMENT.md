# Database Deployment Guide

## Quick Start

Deploy the complete database schema to a PostgreSQL database:

```bash
./deploy-database.sh
```

This will use default values:
- Database: `xpurt_dev_db`
- Host: `localhost`
- Port: `5432`
- User: `postgres`
- Password: `postgres`

## Custom Deployment

```bash
# Custom database name
./deploy-database.sh xpurt_prod_db

# Full customization
./deploy-database.sh <database_name> <host> <port> <user> <password>
```

Example:
```bash
./deploy-database.sh xpurt_prod_db db.example.com 5432 postgres mypassword
```

## What Gets Deployed

The script applies all migrations in the correct dependency order:

1. **Core Tables** (Account & Profile)
   - `account`
   - `candidate_profile`
   - `skill`
   - `candidate_skill`

2. **Organization Tables**
   - `organization`
   - `org_user`

3. **Job Posting Tables**
   - `job_posting`
   - `job_required_skill`
   - Search functions and triggers

4. **Application Tables**
   - `job_application`

5. **Screening & Assessment Tables**
   - `assessment`
   - `assessment_attempt`
   - `assessment_assignment`

6. **Interview Tables**
   - `interview`
   - `feedback`

7. **Notification & Audit Tables**
   - `notification`
   - `audit_log`

8. **Billing Tables**
   - `subscription_plan`
   - `organization_subscription`
   - `invoice`
   - `payment`

9. **Billing Views & Materialized Views**
   - `admin_org_summary` (materialized view)
   - `seat_reconciliation` (regular view)
   - `refresh_admin_org_summary()` function

10. **Seed Data**
    - 3 subscription plans (Starter, Professional, Enterprise)

## Expected Results

After deployment, you should have:
- **20 tables**
- **1 materialized view** (`admin_org_summary`)
- **1 regular view** (`seat_reconciliation`)
- **3 subscription plans** seeded

## Manual Migration (Alternative)

If you prefer to run migrations manually using Flyway Maven plugin:

```bash
# Set JAVA_HOME if needed (adjust path to your Java 21 installation)
export JAVA_HOME=/path/to/java21

# Run migrations for each service
cd account-service && mvn flyway:migrate
cd ../organization-service && mvn flyway:migrate
cd ../job-service && mvn flyway:migrate
cd ../application-service && mvn flyway:migrate
cd ../screening-service && mvn flyway:migrate
cd ../interview-service && mvn flyway:migrate
cd ../notification-service && mvn flyway:migrate
cd ../billing-service && mvn flyway:migrate
```

## Verification

After deployment, verify the database:

```bash
psql -h localhost -U postgres -d xpurt_dev_db -c "\dt"  # List tables
psql -h localhost -U postgres -d xpurt_dev_db -c "\dm"  # List materialized views
psql -h localhost -U postgres -d xpurt_dev_db -c "\dv"   # List regular views
```

## Troubleshooting

- **Database doesn't exist**: The script will attempt to create it automatically
- **Permission errors**: Ensure the database user has CREATE privileges
- **Migration conflicts**: The script uses `CREATE OR REPLACE` for views, but tables must be created fresh
- **Connection issues**: Verify PostgreSQL is running and accessible

## Production Deployment

For production deployments:

1. **Backup existing database** (if upgrading):
   ```bash
   pg_dump -h localhost -U postgres xpurt_prod_db > backup_$(date +%Y%m%d).sql
   ```

2. **Run deployment script**:
   ```bash
   ./deploy-database.sh xpurt_prod_db prod-db.example.com 5432 postgres <secure_password>
   ```

3. **Verify deployment**:
   ```bash
   psql -h prod-db.example.com -U postgres -d xpurt_prod_db -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';"
   ```

4. **Refresh materialized view** (if needed):
   ```sql
   SELECT refresh_admin_org_summary();
   ```
