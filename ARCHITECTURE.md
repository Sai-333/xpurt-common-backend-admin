# Architecture Overview

## System Design

Xpurt Connect backend is designed as a **modular monolith** following Domain-Driven Design (DDD) principles. The architecture enables future migration to microservices while maintaining clean boundaries and separation of concerns.

## Module Responsibilities

### Core Services

1. **auth-service** (Port 8080)
   - User authentication (JWT)
   - Token management (access + refresh)
   - Password hashing
   - Invite token validation

2. **account-service** (Port 8087)
   - Account CRUD operations
   - Profile management

3. **organization-service** (Port 8081)
   - Organization management
   - Team member invites
   - Role and permission management
   - Seat accounting

4. **job-service** (Port 8083)
   - Job posting creation/editing
   - Job search (full-text + filters)
   - Job publishing workflow

5. **application-service** (Port 8084)
   - Job application submission
   - Application status management
   - Application listing for employers

6. **screening-service** (Port 8088)
   - Assessment creation
   - Assessment attempt management
   - Auto-grading logic

7. **interview-service** (Port 8089)
   - Interview scheduling
   - Interview feedback collection
   - Calendar integration

8. **billing-service** (Port 8085)
   - Subscription management
   - Invoice generation
   - Payment processing
   - Background invoice generation

9. **notification-service** (Port 8082)
   - Email notifications (SendGrid)
   - Push notifications (FCM)
   - In-app notifications
   - Event-driven notification triggers

10. **search-worker**
    - Kafka consumer for job events
    - Elasticsearch indexing
    - Search index updates

11. **api-gateway** (Port 8086)
    - API routing
    - Request aggregation
    - Authentication forwarding

## Data Flow

### Request Flow

```
Client → API Gateway → Service → Use Case → Domain Service → Repository → Database
```

### Event Flow

```
Domain Event → Event Producer → Kafka → Event Consumer → External Service
```

## Domain Events

Events are published to Kafka topics:

- `job-published` - When job is published
- `job-updated` - When job is updated
- `application-submitted` - New application
- `assessment-completed` - Assessment finished
- `interview-scheduled` - Interview scheduled
- `subscription-created` - New subscription
- `invoice-created` - Invoice generated
- `payment-succeeded` - Payment completed
- `org-user-invited` - User invited

## Database Strategy

- **Single Database** - All services share PostgreSQL database
- **Schema Separation** - Each service has its own Flyway migrations
- **Shared Tables** - `account` table shared across services
- **Materialized Views** - For reporting and admin dashboards

## Security Architecture

### Authentication Flow

1. User registers/logs in via `auth-service`
2. JWT access token (15 min) + refresh token (30 days) issued
3. Access token included in `Authorization: Bearer <token>` header
4. `JwtAuthenticationFilter` validates token on each request
5. Account ID extracted and set in SecurityContext

### Authorization

- **Role-based**: Account type (CANDIDATE, EMPLOYER, ADMIN)
- **Org-scoped**: Organization roles (OWNER, ADMIN, HR_MANAGER, etc.)
- **Permission-based**: Fine-grained permissions in `org_user.permissions` JSONB

### Seat Enforcement

- Server-side validation of `seat_consumed` flag
- Seat count checked before allowing org actions
- Subscription limits enforced in billing-service

## Integration Points

### External Services

1. **Object Storage** (S3/MinIO)
   - Resume storage
   - Document uploads
   - Presigned URLs for direct uploads

2. **Search** (Elasticsearch)
   - Job search indexing
   - Full-text search with filters
   - Relevance scoring

3. **Payment** (Stripe/Razorpay)
   - Subscription payments
   - Invoice payments
   - Refunds

4. **Email** (SendGrid)
   - Invite emails
   - Application notifications
   - System notifications

5. **Push** (FCM)
   - Mobile push notifications
   - Real-time updates

## Deployment Strategy

### Development
- Run all services locally
- Use Docker Compose for infrastructure (Postgres, Kafka, etc.)

### Production
- Each service can be deployed independently
- Shared database with connection pooling
- Kafka cluster for event streaming
- Load balancer in front of services

## Migration to Microservices

The current architecture supports easy migration:

1. **Database per Service** - Move Flyway migrations to service-specific databases
2. **API Gateway** - Already in place for routing
3. **Event-Driven** - Events enable async communication
4. **Service Discovery** - Add Eureka/Consul when needed
5. **Configuration** - Externalize with Config Server

## Performance Considerations

- **Database Indexes** - Optimized for common queries
- **Full-Text Search** - PostgreSQL tsvector for job search
- **Caching** - Redis can be added for frequently accessed data
- **Connection Pooling** - HikariCP configured
- **Async Processing** - Kafka for background jobs

## Monitoring & Observability

- **Logging** - Structured logging with correlation IDs
- **Metrics** - Spring Boot Actuator endpoints
- **Tracing** - Can add distributed tracing (Zipkin/Jaeger)
- **Health Checks** - Actuator health endpoints

