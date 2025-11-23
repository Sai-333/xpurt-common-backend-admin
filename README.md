# Xpurt Connect - Common Backend

A Java + Spring Boot, Maven multi-module backend implementing business logic and data layer for a job marketplace application. Built following Domain-Driven Design (DDD) principles as a modular monolith with clean package boundaries for future microservices migration.

## Architecture

### Modular Structure

The project is organized as a Maven multi-module project with the following modules:

- **xpurt-backend** (parent) - Parent POM with dependency management
- **common-lib** - Shared DTOs, exceptions, utilities, and integration adapters
- **auth-service** - Authentication and authorization (JWT, RBAC)
- **account-service** - Account management
- **organization-service** - Organization and team management
- **job-service** - Job posting management
- **application-service** - Job application management
- **screening-service** - Assessment and screening
- **interview-service** - Interview scheduling and feedback
- **billing-service** - Subscription, invoicing, and payments
- **notification-service** - Email and push notifications
- **search-worker** - Background worker for search indexing
- **api-gateway** - BFF (Backend for Frontend) for mobile/web
- **integration-tests** - Integration test harness

### DDD Package Structure

Each module follows this structure:

```
src/main/java/com/xpurt/{context}/
  domain/
    model/             # Entities, value objects
    repository/        # Repository interfaces
    service/           # Domain services
  application/
    usecase/           # Application services / use cases
    dto/               # Application DTOs
  infra/
    persistence/       # JPA entities & Spring Data repos
    messaging/          # Event producers/consumers
    adapters/          # External integration code
  adapter/
    rest/              # Controllers / endpoints
```

## Database Schema

PostgreSQL database with Flyway migrations. Key tables:

- `account` - User accounts
- `candidate_profile` - Candidate profiles and resumes
- `organization` - Organizations
- `org_user` - Organization user memberships with roles
- `job_posting` - Job postings with full-text search
- `job_application` - Applications
- `assessment` / `assessment_attempt` - Screening assessments
- `interview` / `feedback` - Interview management
- `subscription_plan` / `organization_subscription` - Billing
- `invoice` / `payment` - Invoicing and payments
- `notification` / `audit_log` - Notifications and audit trail

### Indexes

- Full-text search on `job_posting` (tsvector)
- Frequently filtered fields (status, org_id)
- Unique constraints (account.email, subscription.org unique)

### Materialized Views

- `admin_org_summary` - Admin dashboard aggregated metrics
- `seat_reconciliation` - Seat usage reconciliation view

## Security

### Authentication

- JWT-based authentication with access and refresh tokens
- Token expiration: 15 minutes (access), 30 days (refresh)
- Password hashing using BCrypt

### Authorization

- Role-based access control (RBAC)
- Roles: CANDIDATE, EMPLOYER, ADMIN
- Organization roles: OWNER, ADMIN, HR_MANAGER, RECRUITER, INTERVIEWER, VIEWER
- JWT claims include account ID, email, type, and role
- Org-scoped endpoints validate organization membership

### Invite Flow

- Invite token generation with 7-day expiration
- Single-use tokens
- Token validation endpoint
- Seat enforcement server-side

## API Endpoints

### Auth

- `POST /auth/register` - Register new account
- `POST /auth/login` - Login
- `POST /auth/refresh` - Refresh access token
- `POST /auth/invite/accept` - Accept organization invite
- `GET /auth/invite/validate` - Validate invite token

### Candidate

- `GET /candidates/{id}` - Get candidate profile
- `PUT /candidates/{id}` - Update profile
- `POST /candidates/{id}/resume` - Upload resume
- `GET /candidates/{id}/applications` - Get applications

### Jobs

- `POST /orgs/{orgId}/jobs` - Create job posting
- `PUT /orgs/{orgId}/jobs/{jobId}` - Update job
- `GET /jobs` - Search jobs (full-text + filters)
- `GET /jobs/{jobId}` - Get job details
- `POST /jobs/{jobId}/apply` - Apply to job

### Applications

- `GET /orgs/{orgId}/jobs/{jobId}/applications` - List applications
- `PATCH /applications/{appId}/status` - Update status

### Assessments

- `POST /assessments` - Create assessment
- `POST /assessments/{id}/attempts` - Submit attempt

### Interviews

- `POST /applications/{appId}/interviews` - Schedule interview
- `GET /interviews/{id}` - Get interview details
- `POST /interviews/{id}/feedback` - Submit feedback

### Billing/Admin

- `GET /admin/orgs` - List organizations
- `GET /admin/orgs/{orgId}` - Get org details
- `GET /orgs/{orgId}/subscription` - Get subscription
- `POST /orgs/{orgId}/invite` - Invite user
- `GET /admin/invoices` - List invoices
- `POST /admin/invoices/{id}/retry` - Retry payment

## Domain Events

Event-driven architecture using Kafka:

- `JobPublished` - Job published/updated
- `ApplicationSubmitted` - New application
- `AssessmentCompleted` - Assessment submitted
- `InterviewScheduled` - Interview scheduled
- `SubscriptionCreated` - New subscription
- `InvoiceCreated` - Invoice generated
- `PaymentSucceeded` - Payment completed
- `OrgUserInvited` - User invited

### Event Consumers

- **search-worker** - Subscribes to `JobPublished`/`JobUpdated`, updates Elasticsearch
- **notification-service** - Subscribes to application/interview events, sends emails/push

## External Services Integration

All external services support **mock implementations for local development** and can be switched to real services via configuration.

### File Storage (Local File System / S3/MinIO)

- Interface: `FileStorageService`
- Implementations:
  - `LocalFileStorageService` - Local file system storage (default)
  - `S3FileStorageService` - S3/MinIO storage
- Configuration: Set `storage.type=file` (default) or `storage.type=s3`

### SMS Service

- Interface: `SmsService`
- Implementations:
  - `MockSmsService` - Logs SMS to file (default, for development)
  - `TwilioSmsService` - Twilio SMS (production)
- Configuration: Set `sms.type=mock` (default) or `sms.type=twilio`

### Resume Parser

- Interface: `ResumeParserService`
- Implementations:
  - `MockResumeParserService` - Returns sample parsed data (default)
  - Real implementations (Affinda, Sovren) - Can be added later
- Configuration: Set `resume.parser.type=mock` (default)

### Video Conferencing

- Interface: `VideoConferenceService`
- Implementations:
  - `MockVideoConferenceService` - Generates mock meeting URLs (default)
  - Real implementations (Zoom, Google Meet) - Can be added later
- Configuration: Set `video.type=mock` (default)

### Calendar Integration

- Interface: `CalendarService`
- Implementations:
  - `MockCalendarService` - Generates ICS files, logs events (default)
  - Real implementations (Google Calendar, Microsoft) - Can be added later
- Configuration: Set `calendar.type=mock` (default)

### Document Generation

- Interface: `DocumentGenerationService`
- Implementations:
  - `LocalPdfService` - Local PDF generation (default)
  - Cloud services (DocRaptor) - Can be added later
- Configuration: Set `document.type=local` (default)

### Search (Elasticsearch/OpenSearch)

- Interface: `SearchService`
- Implementation: `ElasticsearchService`
- Full-text search with filters

### Payment Provider

- Interface: `PaymentService`
- Implementation: `StripePaymentService`
- Supports Razorpay (can be added)

### Email Service

- Interface: `EmailService`
- Implementation: `SendGridEmailService`
- Template-based emails

### Push Notifications

- Interface: `PushNotificationService`
- Implementation: `FcmPushNotificationService`
- FCM integration

## Configuration

### Development (Default - All Mocks)

All services default to mock implementations for local development:

```yaml
sms:
  type: mock  # Logs to ./logs/sms-mock.log

resume:
  parser:
    type: mock  # Returns sample data

video:
  type: mock  # Generates mock URLs

calendar:
  type: mock  # Generates ICS files

document:
  type: local  # Local PDF generation

storage:
  type: file  # Local file system
```

### Production Configuration

Switch to real services by changing configuration:

```bash
# SMS
SMS_TYPE=twilio
SMS_TWILIO_ACCOUNT_SID=your-sid
SMS_TWILIO_AUTH_TOKEN=your-token
SMS_TWILIO_FROM_NUMBER=+1234567890

# File Storage
STORAGE_TYPE=s3
STORAGE_S3_BUCKET=xpurt-resumes
STORAGE_S3_ACCESS_KEY=your-key
STORAGE_S3_SECRET_KEY=your-secret
STORAGE_S3_REGION=us-east-1

# Email
SENDGRID_API_KEY=your-api-key
SENDGRID_FROM_EMAIL=noreply@xpurt.com

# Payment
STRIPE_SECRET_KEY=your-secret-key

# Search
ELASTICSEARCH_HOST=localhost:9200

# Push
FCM_SERVER_KEY=your-server-key
```

See `EXTERNAL_SERVICES.md` for complete list of all external services and configuration options.

## Running the Application

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- Kafka (for event-driven features)
- Elasticsearch (optional, for search)
- MinIO/S3 (optional, for file storage)

### Setup

1. **Database Setup**

Create the database and run migrations:

```bash
# Create database (if it doesn't exist)
createdb xpurt_db

# Run database migrations using the deployment script
./deploy-database.sh xpurt_db

# Or use default database name
./deploy-database.sh
```

For detailed database deployment instructions, see [DEPLOYMENT.md](DEPLOYMENT.md).

2. **Infrastructure Setup**

Using Docker Compose (recommended):

```bash
# Minimal setup (PostgreSQL + Kafka)
docker compose -f docker-compose.minimal.yml up -d

# Full setup (PostgreSQL + Kafka + Elasticsearch + MinIO)
docker compose up -d
```

If you encounter network/timeout issues, see `DOCKER_SETUP.md` for troubleshooting.

Alternatively, install services locally (see `DOCKER_SETUP.md`).

3. **Build**

```bash
mvn clean install
```

4. **Run Services**

Each service can be run independently in separate terminals:

```bash
# Auth Service (Port 8080)
cd auth-service
mvn spring-boot:run

# Organization Service (Port 8081)
cd organization-service
mvn spring-boot:run

# Job Service (Port 8083)
cd job-service
mvn spring-boot:run

# Application Service (Port 8084)
cd application-service
mvn spring-boot:run
```

**Note:** Services must be restarted after code changes to load new implementations.

## Testing

### Unit Tests

Each module includes unit tests for use cases and domain logic.

### Integration Tests

The `integration-tests` module provides:
- Testcontainers for PostgreSQL and Kafka
- End-to-end workflow tests
- API integration tests

Run tests:

```bash
mvn test
```

## Background Workers

### Billing Worker

- Generates invoices on subscription events
- Processes payment retries
- Updates subscription status

### Search Worker

- Indexes jobs to Elasticsearch
- Updates search index on job changes
- Handles search queries

## Development Guidelines

### DDD Principles

1. **Domain Layer** - Pure business logic, no framework dependencies
2. **Application Layer** - Use cases orchestrate domain services
3. **Infrastructure Layer** - Technical implementations (JPA, Kafka, etc.)
4. **Adapter Layer** - External interfaces (REST, messaging)

### Code Style

- Use Lombok for boilerplate reduction
- Follow Java naming conventions
- Document public APIs
- Write unit tests for use cases

### Adding New Features

1. Define domain models in `domain/model`
2. Create repository interfaces in `domain/repository`
3. Implement use cases in `application/usecase`
4. Create DTOs in `application/dto`
5. Add REST endpoints in `adapter/rest`
6. Add Flyway migrations for schema changes
7. Publish domain events for important actions

## Future Enhancements

- Split into microservices
- Add GraphQL API
- Implement WebSocket for real-time notifications
- Add comprehensive API documentation (OpenAPI/Swagger)
- Implement rate limiting
- Add distributed tracing
- Implement CQRS for read-heavy operations

## License

Proprietary - Xpurt Connect
