# Xpurt Connect - Service Specification & Implementation Checklist

## Personas

1. **Candidate (Alice)** - Employee / Job Seeker
2. **Org Owner (Raj)** - Employer / Primary admin
3. **Org HR / Recruiter / Interviewer (Priya)** - Child users with org-scoped permissions
4. **Super-Admin / PlatformOps** - Platform admin
5. **Guest** - Unauthenticated visitor

---

## 1. Auth & Identity Service

**Port:** 8080  
**Personas:** Candidate, Org Owner, Org HR, Super-Admin, Guest

### Use Cases / APIs

#### Authentication & Registration
- **POST /auth/register** - Register new account (candidate/org owner)
  - Request: `{email, password, type: CANDIDATE|EMPLOYER}`
  - Response: `{accessToken, refreshToken, accountId, email, type}`
  - **Event:** `UserRegistered`
  - **Permissions:** Public
  - **Acceptance:** JWT tokens generated; account created with hashed password

- **POST /auth/login** - Login with email/password
  - Request: `{email, password}`
  - Response: `{accessToken, refreshToken, accountId, email, type}`
  - **Event:** `UserLoggedIn`
  - **Permissions:** Public
  - **Acceptance:** Valid credentials return tokens; invalid returns 401

- **POST /auth/refresh** - Refresh access token
  - Request: `{refreshToken}`
  - Response: `{accessToken, refreshToken}` (refresh token rotated)
  - **Event:** None
  - **Permissions:** Valid refresh token required
  - **Acceptance:** New access token issued; old refresh token invalidated

- **POST /auth/logout** - Logout / revoke refresh token
  - Request: `{refreshToken}`
  - Response: `{success: true}`
  - **Event:** `UserLoggedOut`
  - **Permissions:** Authenticated
  - **Acceptance:** Refresh token blacklisted/invalidated

#### Password Management
- **POST /auth/forgot** - Request password reset
  - Request: `{email}`
  - Response: `{message: "Reset link sent"}`
  - **Event:** `PasswordResetRequested`
  - **Permissions:** Public
  - **Acceptance:** Reset token generated and sent via email (mock)

- **POST /auth/reset** - Reset password with token
  - Request: `{token, newPassword}`
  - Response: `{success: true}`
  - **Event:** `PasswordReset`
  - **Permissions:** Valid reset token
  - **Acceptance:** Password updated; token invalidated

#### Invite Management
- **POST /auth/invite/accept** - Accept organization invite
  - Request: `{inviteToken, accountId}`
  - Response: `{orgId, orgUserId, role}`
  - **Event:** `InviteAccepted`
  - **Permissions:** Valid invite token
  - **Acceptance:** OrgUser created/activated; invite token single-use

- **GET /auth/invite/validate?token={token}** - Validate invite token
  - Response: `{valid: true, orgId, email, role, expiresAt}`
  - **Event:** None
  - **Permissions:** Public
  - **Acceptance:** Returns invite details if valid and not expired

#### Profile Management (Self)
- **GET /auth/me** - Get current user profile
  - Response: `{accountId, email, type, createdAt, active}`
  - **Permissions:** Authenticated (self)
  - **Acceptance:** Returns authenticated user's account info

- **PUT /auth/me** - Update own profile (minimal)
  - Request: `{email?}`
  - Response: `{accountId, email, type}`
  - **Event:** `ProfileUpdated`
  - **Permissions:** Authenticated (self)
  - **Acceptance:** Profile updated; email change triggers verification

- **DELETE /auth/me** - Request account deletion
  - Response: `{message: "Deletion scheduled"}`
  - **Event:** `AccountDeletionRequested`
  - **Permissions:** Authenticated (self)
  - **Acceptance:** Account marked for deletion; PII anonymized (GDPR)

#### Admin User Management
- **GET /admin/users** - List all users (paginated)
  - Query: `?page=0&size=20&type=CANDIDATE&active=true`
  - Response: `Page<AccountResponse>`
  - **Permissions:** SUPER_ADMIN role
  - **Acceptance:** Returns paginated list of all accounts

- **GET /admin/users/{id}** - Get user by ID
  - Response: `AccountResponse`
  - **Permissions:** SUPER_ADMIN role
  - **Acceptance:** Returns account details

- **PUT /admin/users/{id}** - Update user (admin)
  - Request: `{active?, type?}`
  - Response: `AccountResponse`
  - **Event:** `UserUpdated`
  - **Permissions:** SUPER_ADMIN role
  - **Acceptance:** User updated; audit log entry created

- **DELETE /admin/users/{id}** - Delete user (admin)
  - Response: `{success: true}`
  - **Event:** `UserDeleted`
  - **Permissions:** SUPER_ADMIN role
  - **Acceptance:** User deleted; PII anonymized

#### Social Login / Account Linking
- **POST /auth/link** - Link social account
  - Request: `{provider: GOOGLE|LINKEDIN, token}`
  - Response: `{linked: true, provider}`
  - **Event:** `AccountLinked`
  - **Permissions:** Authenticated
  - **Acceptance:** Social account linked to existing account

#### Email Verification
- **POST /auth/verify** - Verify email with token
  - Request: `{token}`
  - Response: `{verified: true}`
  - **Event:** `EmailVerified`
  - **Permissions:** Valid verification token
  - **Acceptance:** Email marked as verified

### Domain Events
- `UserRegistered` - New account created
- `UserLoggedIn` - User authenticated
- `UserLoggedOut` - User logged out
- `InviteAccepted` - Organization invite accepted
- `PasswordResetRequested` - Password reset requested
- `PasswordReset` - Password reset completed
- `AccountLinked` - Social account linked
- `EmailVerified` - Email verified
- `UserUpdated` - User updated by admin
- `UserDeleted` - User deleted
- `AccountDeletionRequested` - Account deletion requested

### Permissions / RBAC
- **Self endpoints:** Require valid JWT token; principal must match resource
- **Org-scoped endpoints:** Require `org_id` claim and role check (OWNER, ADMIN, HR_MANAGER)
- **Admin endpoints:** Require `SUPER_ADMIN` role in JWT claims
- **Public endpoints:** No authentication required

### Acceptance Criteria
- ✅ JWT access tokens expire in 15 minutes; refresh tokens in 30 days
- ✅ Refresh token rotation: new refresh token issued on refresh
- ✅ Invite tokens are single-use and expire after 7 days
- ✅ Super-admin endpoints list users across all organizations
- ✅ Password hashing uses BCrypt with appropriate cost factor
- ✅ Email verification tokens expire after 24 hours

---

## 2. Account / CandidateProfile Service

**Port:** 8087  
**Personas:** Candidate (primary), Org Owner (view limited), Org HR (view limited), Super-Admin

### Use Cases / APIs

#### Profile CRUD
- **POST /candidates** - Create candidate profile
  - Request: `{accountId, firstName, lastName, phone?, location?, bio?}`
  - Response: `CandidateProfileResponse`
  - **Event:** `ProfileCreated`
  - **Permissions:** Authenticated (self or admin)
  - **Acceptance:** Profile created; linked to account

- **PUT /candidates/{id}** - Update candidate profile
  - Request: `{firstName?, lastName?, phone?, location?, bio?, skills?}`
  - Response: `CandidateProfileResponse`
  - **Event:** `ProfileUpdated`
  - **Permissions:** Candidate (own profile) or Super-Admin
  - **Acceptance:** Profile updated; event emitted for search index update

- **GET /candidates/{id}** - Get candidate profile
  - Response: `CandidateProfileResponse`
  - **Permissions:** 
    - Candidate (own profile)
    - Org users (if candidate applied to org's job)
    - Super-Admin (all profiles)
  - **Acceptance:** Returns profile with skills, experience, education

- **GET /candidates/me** - Get own profile
  - Response: `CandidateProfileResponse`
  - **Permissions:** Authenticated candidate
  - **Acceptance:** Returns authenticated candidate's profile

- **DELETE /candidates/{id}** - Delete/anonymize profile
  - Response: `{success: true}`
  - **Event:** `ProfileDeleted`
  - **Permissions:** Candidate (own profile) or Super-Admin
  - **Acceptance:** Profile anonymized; PII removed; audit log kept

#### Resume Management
- **POST /candidates/{id}/resume** - Upload resume
  - Request: `multipart/form-data` (file)
  - Response: `{resumeUrl, resumeParsed: {...}}`
  - **Event:** `ResumeUploaded`
  - **Permissions:** Candidate (own profile)
  - **Acceptance:** 
    - File saved to S3/MinIO
    - Resume parsed (mock parser returns structured data)
    - `resume_parsed` JSON stored in `candidate_profile.resume_parsed`
    - Event emitted for search index update

#### Skills Management
- **POST /candidates/{id}/skills** - Add/update skills
  - Request: `{skillIds: [UUID], proficiency?: BEGINNER|INTERMEDIATE|ADVANCED|EXPERT}`
  - Response: `{skills: [...]}`
  - **Event:** `ProfileUpdated`
  - **Permissions:** Candidate (own profile)
  - **Acceptance:** Skills linked to candidate; proficiency levels stored

#### External Import
- **POST /candidates/{id}/import** - Import from LinkedIn/resume
  - Request: `{source: LINKEDIN|RESUME, data: {...}}`
  - Response: `CandidateProfileResponse`
  - **Event:** `ProfileImported`
  - **Permissions:** Candidate (own profile)
  - **Acceptance:** Profile data imported and merged

### Domain Events
- `ProfileCreated` - New candidate profile created
- `ProfileUpdated` - Profile updated (triggers search index update)
- `ResumeUploaded` - Resume uploaded and parsed
- `ProfileDeleted` - Profile deleted/anonymized
- `ProfileImported` - Profile imported from external source

### Permissions / RBAC
- **Candidate:** Can create/edit own profile
- **Org users:** Can view candidate profiles only when:
  - Candidate applied to org's job, OR
  - Candidate explicitly shared profile (contact invite)
- **Super-Admin:** Can view all profiles (audit only)

### Acceptance Criteria
- ✅ Resume file saved to object store (S3/MinIO); URL stored in DB
- ✅ Resume parsed result stored in `candidate_profile.resume_parsed` JSON
- ✅ Profile updates emit `ProfileUpdated` event for search index
- ✅ Skills linked via `candidate_skill` junction table
- ✅ Profile deletion anonymizes PII but keeps audit logs

---

## 3. Organization Service

**Port:** 8081  
**Personas:** Org Owner, Org HR, Super-Admin

### Use Cases / APIs

#### Organization CRUD
- **POST /orgs** - Create organization
  - Request: `{name, domain?, size: STARTUP|SMALL|MEDIUM|LARGE, industry?}`
  - Response: `OrganizationResponse`
  - **Event:** `OrgCreated`
  - **Permissions:** Authenticated (becomes owner)
  - **Acceptance:** Org created; creator becomes `org_user` with OWNER role

- **PUT /orgs/{orgId}** - Update organization
  - Request: `{name?, domain?, size?, industry?}`
  - Response: `OrganizationResponse`
  - **Event:** `OrgUpdated`
  - **Permissions:** Org Owner or Admin
  - **Acceptance:** Org updated; audit log entry

- **GET /orgs/{orgId}** - Get organization details
  - Response: `OrganizationResponse`
  - **Permissions:** Org user or Super-Admin
  - **Acceptance:** Returns org details with subscription info

- **GET /admin/orgs** - List all organizations (admin)
  - Query: `?page=0&size=20&active=true`
  - Response: `Page<OrganizationResponse>`
  - **Permissions:** Super-Admin
  - **Acceptance:** Returns paginated list of all orgs

#### Invite Management
- **POST /orgs/{orgId}/invite** - Invite org user
  - Request: `{email, role: OWNER|ADMIN|HR_MANAGER|RECRUITER|INTERVIEWER|VIEWER, accountId?}`
  - Response: `{orgUserId, inviteToken, expiresAt}`
  - **Event:** `OrgUserInvited`
  - **Permissions:** Org Owner or Admin
  - **Acceptance:** 
    - Invite token generated (7-day expiry)
    - `org_user` created with `seat_consumed=false`
    - Seat enforcement: cannot exceed `seats_purchased`
    - Email sent with invite link (mock)

- **GET /orgs/{orgId}/invites** - List pending invites
  - Response: `List<InviteResponse>`
  - **Permissions:** Org Owner or Admin
  - **Acceptance:** Returns pending invites with expiry info

#### Org User Management
- **GET /orgs/{orgId}/users** - List org users
  - Response: `List<OrgUserResponse>`
  - **Permissions:** Org user (view own org)
  - **Acceptance:** Returns all org users with roles

- **PUT /orgs/{orgId}/users/{id}** - Update org user (role change)
  - Request: `{role?, permissions?}`
  - Response: `OrgUserResponse`
  - **Event:** `OrgUserRoleChanged`
  - **Permissions:** Org Owner or Admin
  - **Acceptance:** Role updated; audit log entry; seat consumption recalculated

- **DELETE /orgs/{orgId}/users/{id}** - Remove org user
  - Response: `{success: true}`
  - **Event:** `OrgUserRemoved`
  - **Permissions:** Org Owner or Admin
  - **Acceptance:** User removed; seat freed if `seat_consumed=true`

#### Seat Management
- **GET /orgs/{orgId}/seats** - Get seat usage
  - Response: `{purchased: 10, used: 7, available: 3}`
  - **Permissions:** Org Owner, Admin, or Billing Viewer
  - **Acceptance:** Returns seat counts from subscription

- **POST /orgs/{orgId}/seats/assign** - Assign seat (admin)
  - Request: `{orgUserId}`
  - Response: `{seatConsumed: true}`
  - **Event:** `SeatAssigned`
  - **Permissions:** Org Owner or Admin
  - **Acceptance:** Seat assigned; `seat_consumed=true`; cannot exceed purchased

#### Admin Operations
- **POST /admin/orgs/{orgId}/suspend** - Suspend organization
  - Request: `{reason?}`
  - Response: `{suspended: true}`
  - **Event:** `OrgSuspended`
  - **Permissions:** Super-Admin
  - **Acceptance:** Org suspended; all org users blocked; audit log entry

- **POST /admin/orgs/{orgId}/reactivate** - Reactivate organization
  - Response: `{active: true}`
  - **Event:** `OrgReactivated`
  - **Permissions:** Super-Admin
  - **Acceptance:** Org reactivated; users can access again

### Domain Events
- `OrgCreated` - New organization created
- `OrgUpdated` - Organization updated
- `OrgUserInvited` - User invited to organization
- `OrgUserAdded` - User added to organization (invite accepted)
- `OrgUserRoleChanged` - Org user role changed
- `OrgUserRemoved` - User removed from organization
- `SeatAssigned` - Seat assigned to user
- `OrgSuspended` - Organization suspended
- `OrgReactivated` - Organization reactivated

### Permissions / RBAC
- **Invite/seat management:** Limited to Owner or Admin
- **Billing Viewer:** Can only view seats, not manage
- **Seat enforcement:** Server-side check on invite & user creation
- **Role hierarchy:** OWNER > ADMIN > HR_MANAGER > RECRUITER > INTERVIEWER > VIEWER

### Acceptance Criteria
- ✅ Invite creates `org_user` with `invite_token` (7-day expiry)
- ✅ Seat enforcement: cannot create more `seat_consuming` users than `seats_purchased`
- ✅ Invite tokens are single-use
- ✅ Audit log entry on role changes and suspensions
- ✅ Seat count updated when user added/removed

---

## 4. Job Service

**Port:** 8083  
**Personas:** Org Owner, Org HR, Candidate, Super-Admin, Guest

### Use Cases / APIs

#### Job CRUD
- **POST /orgs/{orgId}/jobs** - Create job posting (draft)
  - Request: `{title, description, requirements?, responsibilities?, location?, remoteType: REMOTE|HYBRID|ONSITE, salaryMin?, salaryMax?, currency?, employmentType: FULL_TIME|PART_TIME|CONTRACT, tags?, requiredSkillIds?}`
  - Response: `JobResponse`
  - **Event:** `JobCreated`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Job created in DRAFT status

- **PUT /orgs/{orgId}/jobs/{jobId}** - Update job posting
  - Request: Same as create (all fields optional)
  - Response: `JobResponse`
  - **Event:** `JobUpdated`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Job updated; if published, event emitted

- **GET /jobs/{jobId}** - Get job details
  - Response: `JobResponse`
  - **Permissions:** Public (published jobs) or Org user (all jobs in org)
  - **Acceptance:** Returns job with full details

- **DELETE /orgs/{orgId}/jobs/{jobId}** - Delete/archive job
  - Response: `{success: true}`
  - **Event:** `JobDeleted`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Job archived/deleted; removed from search index

#### Job Publishing
- **POST /orgs/{orgId}/jobs/{jobId}/publish** - Publish job
  - Response: `JobResponse`
  - **Event:** `JobPublished`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** 
    - Status changed to PUBLISHED
    - `JobPublished` event emitted
    - Search worker indexes job

- **POST /orgs/{orgId}/jobs/{jobId}/unpublish** - Unpublish job
  - Response: `JobResponse`
  - **Event:** `JobUnpublished`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Status changed to DRAFT; removed from public search

#### Job Search (Public)
- **GET /jobs** - Search jobs
  - Query: `?query=software engineer&location=remote&page=0&size=20&sort=relevance`
  - Response: `Page<JobResponse>`
  - **Permissions:** Public
  - **Acceptance:** 
    - Full-text search on title/description
    - Filters: location, remoteType, employmentType, salary range
    - Pagination and sorting
    - Only returns PUBLISHED jobs

#### Job Metrics (Employer)
- **GET /orgs/{orgId}/jobs/{jobId}/metrics** - Get job metrics
  - Response: `{views: 150, applications: 25, shortlisted: 5}`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Returns view count, application count, status breakdown

#### Bulk Operations
- **POST /orgs/{orgId}/jobs/bulk** - Bulk operations
  - Request: `{action: CLOSE|FEATURE|UNFEATURE, jobIds: [UUID]}`
  - Response: `{updated: 5}`
  - **Event:** `JobsBulkUpdated`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Multiple jobs updated; events emitted

### Domain Events
- `JobCreated` - New job posting created
- `JobPublished` - Job published (triggers search indexing)
- `JobUpdated` - Job updated (if published, triggers re-indexing)
- `JobUnpublished` - Job unpublished
- `JobDeleted` - Job deleted/archived
- `JobsBulkUpdated` - Multiple jobs updated

### Permissions / RBAC
- **Create/publish:** Only Owner/Recruiter within their org
- **Public GET:** Allowed for search (published jobs only)
- **Metrics:** Only org users can view metrics for their org's jobs

### Acceptance Criteria
- ✅ Publishing emits `JobPublished` event
- ✅ Search worker indexes job within eventual consistency window
- ✅ Public search returns results with filters and pagination
- ✅ Full-text search works on title and description
- ✅ Job metrics track views and applications

---

## 5. Application Lifecycle Service

**Port:** 8084  
**Personas:** Candidate, Org HR, Org Owner, Interviewer, Super-Admin

### Use Cases / APIs

#### Application Submission
- **POST /jobs/{jobId}/apply** - Apply to job
  - Request: `{coverLetter?, resumeUrl?}`
  - Response: `ApplicationResponse`
  - **Event:** `ApplicationSubmitted`
  - **Permissions:** Authenticated candidate
  - **Acceptance:** 
    - Application created with APPLIED status
    - Duplicate application check (one per candidate per job)
    - Event emitted for notification service

#### Candidate View Applications
- **GET /candidates/{id}/applications** - Get candidate's applications
  - Query: `?status=APPLIED&page=0&size=20`
  - Response: `Page<ApplicationResponse>`
  - **Permissions:** Candidate (own applications)
  - **Acceptance:** Returns paginated list of candidate's applications

#### Employer View Applicants
- **GET /orgs/{orgId}/jobs/{jobId}/applications** - Get applicants for job
  - Query: `?status=SHORTLISTED&page=0&size=20&sort=score`
  - Response: `Page<ApplicationResponse>`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Returns paginated, filterable list of applications

- **GET /applications/{id}** - Get application details
  - Response: `ApplicationResponse` (with candidate profile, resume, notes)
  - **Permissions:** 
    - Candidate (own application)
    - Org users (applications for org's jobs)
  - **Acceptance:** Returns full application with candidate details

#### Status Management
- **PATCH /applications/{id}/status** - Update application status
  - Request: `{status: SCREENING|SHORTLISTED|ASSESSMENT|INTERVIEW|OFFERED|HIRED|REJECTED|WITHDRAWN, notes?}`
  - Response: `ApplicationResponse`
  - **Event:** `ApplicationStatusChanged`
  - **Permissions:** Org Owner or Recruiter (for org's jobs)
  - **Acceptance:** 
    - Status updated with validation (state machine)
    - Status history recorded in `status_history` JSON
    - Event emitted for notifications

#### Notes & Comments
- **POST /applications/{id}/notes** - Add note/comment
  - Request: `{note, visibility: INTERNAL|CANDIDATE_VISIBLE}`
  - Response: `{noteId, createdAt}`
  - **Event:** `ApplicationNoteAdded`
  - **Permissions:** Org users (for org's jobs) or Candidate (own application)
  - **Acceptance:** Note stored; timestamped; visibility enforced

#### Shortlist & Bulk Actions
- **POST /applications/{id}/shortlist** - Shortlist application
  - Response: `ApplicationResponse`
  - **Event:** `ApplicationStatusChanged` (status → SHORTLISTED)
  - **Permissions:** Org Owner or Recruiter
  - **Acceptance:** Status changed to SHORTLISTED

- **POST /applications/bulk** - Bulk actions
  - Request: `{action: SHORTLIST|REJECT|MOVE_TO_INTERVIEW, applicationIds: [UUID]}`
  - Response: `{updated: 5}`
  - **Event:** `ApplicationsBulkUpdated`
  - **Permissions:** Org Owner or Recruiter
  - **Acceptance:** Multiple applications updated; events emitted

### Domain Events
- `ApplicationSubmitted` - New application submitted
- `ApplicationStatusChanged` - Application status updated
- `ApplicationNoteAdded` - Note added to application
- `ApplicationsBulkUpdated` - Multiple applications updated

### Permissions / RBAC
- **Candidate:** Can create own application and view own applications
- **Employer users:** Can view applicants for org's jobs
- **Interviewers:** Can add feedback but cannot change billing/subscription
- **Status transitions:** Validated against state machine

### Acceptance Criteria
- ✅ Status history recorded in `status_history` JSON array
- ✅ When status changes to INTERVIEW, interview scheduling flow can be triggered
- ✅ Duplicate application prevention (one per candidate per job)
- ✅ Bulk operations update multiple applications atomically
- ✅ Notes visibility enforced (INTERNAL vs CANDIDATE_VISIBLE)

---

## 6. Screening & Assessment Service

**Port:** 8088  
**Personas:** Candidate, Org HR, Org Owner, Super-Admin

### Use Cases / APIs

#### Assessment Templates
- **POST /assessments** - Create assessment template
  - Request: `{orgId, title, description, questions: [{type: MCQ|CODING|ESSAY, question, options?, correctAnswer?, points}], timeLimitMinutes?}`
  - Response: `AssessmentResponse`
  - **Event:** `AssessmentCreated`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Assessment template created; questions stored

- **GET /orgs/{orgId}/assessments** - List assessments
  - Response: `List<AssessmentResponse>`
  - **Permissions:** Org users (within org)
  - **Acceptance:** Returns all assessments for org

#### Assessment Assignment
- **POST /applications/{appId}/assessments/{assessmentId}/assign** - Assign assessment to application
  - Request: `{deadline?}`
  - Response: `{assignmentId, deadline}`
  - **Event:** `AssessmentAssigned`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** 
    - Assessment assigned to application
    - Candidate notified (event → notification service)
    - Deadline set

#### Assessment Attempts
- **POST /assessments/{id}/attempts/start** - Start assessment attempt
  - Response: `{attemptId, questions: [...], startedAt, expiresAt}`
  - **Event:** `AssessmentAttemptStarted`
  - **Permissions:** Candidate (assigned assessment only)
  - **Acceptance:** 
    - Attempt created with STARTED status
    - Questions provided (shuffled if configured)
    - Timer started

- **POST /assessments/{id}/attempts/{attemptId}/submit** - Submit attempt
  - Request: `{answers: [{questionId, answer}]}`
  - Response: `{attemptId, score, result: PASSED|FAILED, gradedAt}`
  - **Event:** `AssessmentCompleted`
  - **Permissions:** Candidate (own attempt)
  - **Acceptance:** 
    - Attempt submitted
    - Auto-grading for MCQ (if configured)
    - Score calculated and stored
    - Application score updated
    - Result stored in `assessment_attempt.result` JSON

- **GET /assessments/{id}/attempts/{attemptId}** - Get attempt results
  - Response: `{attemptId, score, result, answers: [...], gradedAt}`
  - **Permissions:** 
    - Candidate (own attempt)
    - Org users (attempts for org's assessments)
  - **Acceptance:** Returns attempt with answers and grading

### Domain Events
- `AssessmentCreated` - New assessment template created
- `AssessmentAssigned` - Assessment assigned to application
- `AssessmentAttemptStarted` - Candidate started attempt
- `AssessmentCompleted` - Attempt submitted and graded

### Permissions / RBAC
- **Create/assign:** Only org users for that org
- **Start/submit:** Candidate can only access assigned assessments
- **View results:** Org users can view all attempts for org's assessments

### Acceptance Criteria
- ✅ Auto-grading works for MCQ questions
- ✅ Results recorded in `assessment_attempt.result` JSON
- ✅ Application `overall_score` updated based on assessment score
- ✅ Candidate ranking reflects assessment scores
- ✅ Timer enforcement: attempt cannot be submitted after deadline

---

## 7. Interview Scheduling Service

**Port:** 8089  
**Personas:** Candidate, Org HR, Interviewer, Org Owner, Super-Admin

### Use Cases / APIs

#### Interview Creation
- **POST /applications/{appId}/interviews** - Schedule interview
  - Request: `{proposedSlots: [{startTime, endTime, timezone}], interviewType: VIDEO|PHONE|ONSITE, location?, notes?}`
  - Response: `InterviewResponse`
  - **Event:** `InterviewScheduled`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** 
    - Interview created with SCHEDULED status
    - Proposed slots stored
    - ICS file generated
    - Email sent with calendar invite (mock)

#### Interview Response
- **PATCH /interviews/{id}/respond** - Candidate accept/decline/propose new slots
  - Request: `{action: ACCEPT|DECLINE|PROPOSE, selectedSlotId?, proposedSlots?}`
  - Response: `InterviewResponse`
  - **Event:** `InterviewResponseReceived`
  - **Permissions:** Candidate (own interview)
  - **Acceptance:** 
    - Interview status updated
    - If ACCEPT: interview confirmed with selected slot
    - If PROPOSE: new slots added for employer review

#### Interviewer Assignment
- **PUT /interviews/{id}/assign** - Assign interviewers
  - Request: `{interviewerIds: [UUID]}`
  - Response: `InterviewResponse`
  - **Event:** `InterviewersAssigned`
  - **Permissions:** Org Owner or Recruiter (within org)
  - **Acceptance:** Interviewers assigned; notifications sent

#### Interview Management
- **GET /interviews/{id}** - Get interview details
  - Response: `InterviewResponse` (with slots, interviewers, feedback)
  - **Permissions:** 
    - Candidate (own interview)
    - Assigned interviewers
    - Org users (interviews for org's applications)
  - **Acceptance:** Returns full interview details

- **PATCH /interviews/{id}/status** - Update interview status
  - Request: `{status: SCHEDULED|CONFIRMED|COMPLETED|CANCELLED}`
  - Response: `InterviewResponse`
  - **Event:** `InterviewStatusChanged`
  - **Permissions:** Org users (for org's interviews)
  - **Acceptance:** Status updated; if COMPLETED, feedback can be submitted

#### Feedback
- **POST /interviews/{id}/feedback** - Submit interview feedback
  - Request: `{rating: 1-5, strengths: [...], weaknesses: [...], recommendation: STRONG_HIRE|HIRE|NO_HIRE|STRONG_NO_HIRE, notes?}`
  - Response: `{feedbackId, createdAt}`
  - **Event:** `FeedbackSubmitted`
  - **Permissions:** Assigned interviewer
  - **Acceptance:** 
    - Feedback stored
    - Aggregated to application feedback
    - Multiple interviewers can submit feedback

### Domain Events
- `InterviewScheduled` - Interview scheduled with proposed slots
- `InterviewResponseReceived` - Candidate responded to interview
- `InterviewersAssigned` - Interviewers assigned to interview
- `InterviewStatusChanged` - Interview status updated
- `InterviewCompleted` - Interview marked as completed
- `InterviewCancelled` - Interview cancelled
- `FeedbackSubmitted` - Interview feedback submitted

### Permissions / RBAC
- **Schedule:** Only org users for that org
- **View:** Assigned interviewers and org users can view interview details
- **Feedback:** Only assigned interviewers can submit feedback
- **Candidate:** Can view own scheduled interviews and respond to slots

### Acceptance Criteria
- ✅ ICS file generated and attached to email (or `joinUrl` provided for video)
- ✅ Feedback entries stored and aggregated to application feedback
- ✅ Multiple interviewers can submit feedback for same interview
- ✅ Calendar integration: ICS file contains correct timezone and location
- ✅ Interview status transitions validated (state machine)

---

## 8. Notification Service

**Port:** 8082  
**Personas:** Candidate, Org Owner, Org HR, Interviewer, Super-Admin

### Use Cases / APIs

#### Notification Retrieval
- **GET /accounts/{id}/notifications** - Get notifications
  - Query: `?unreadOnly=true&page=0&size=20&type=EMAIL|PUSH|IN_APP`
  - Response: `Page<NotificationResponse>`
  - **Permissions:** Account owner
  - **Acceptance:** Returns paginated notifications

- **PATCH /notifications/{id}/read** - Mark notification as read
  - Response: `{read: true}`
  - **Permissions:** Account owner
  - **Acceptance:** Notification marked as read

- **PATCH /notifications/bulk-read** - Mark multiple as read
  - Request: `{notificationIds: [UUID]}`
  - Response: `{updated: 5}`
  - **Permissions:** Account owner
  - **Acceptance:** Multiple notifications marked as read

#### Notification Preferences
- **PUT /accounts/{id}/notifications/settings** - Update preferences
  - Request: `{emailEnabled: true, pushEnabled: true, inAppEnabled: true, categories: {applicationUpdates: true, interviewReminders: true, ...}}`
  - Response: `NotificationSettingsResponse`
  - **Permissions:** Account owner
  - **Acceptance:** Preferences updated; used for future notifications

#### Admin Notification Logs
- **GET /admin/notifications** - View notification logs
  - Query: `?accountId=...&type=...&status=SENT|FAILED&page=0&size=20`
  - Response: `Page<NotificationLogResponse>`
  - **Permissions:** Super-Admin
  - **Acceptance:** Returns notification delivery logs

### Domain Events Consumed
- `ApplicationStatusChanged` → Send notification to candidate
- `InterviewScheduled` → Send calendar invite and reminder
- `InviteSent` → Send invite email
- `InvoiceCreated` → Send invoice email
- `PaymentSucceeded` → Send payment confirmation
- `AssessmentAssigned` → Notify candidate
- `FeedbackSubmitted` → Notify candidate (if configured)

### Event-Driven Notifications
The service listens to Kafka events and creates notifications:
- **ApplicationStatusChanged:** Candidate notified of status update
- **InterviewScheduled:** Candidate and interviewers notified
- **InviteSent:** Invitee notified via email
- **InvoiceCreated:** Org owner notified
- **PaymentSucceeded:** Org owner notified

### Permissions
- **Account scoped:** Only the owner can access their notifications
- **Admin:** Super-admin can view notification logs for audit

### Acceptance Criteria
- ✅ Event-based notifications result in stored notification records
- ✅ Mock email/push services called with correct templates
- ✅ Notification preferences respected (user can opt-out)
- ✅ Delivery status tracked (SENT, FAILED, PENDING)
- ✅ In-app notifications stored and queryable

---

## 9. Billing Service

**Port:** 8085  
**Personas:** Org Owner, Super-Admin, Billing Viewer

### Use Cases / APIs

#### Subscription Plans
- **GET /billing/plans** - Get available plans
  - Response: `List<SubscriptionPlanResponse>`
  - **Permissions:** Public
  - **Acceptance:** Returns all active subscription plans

- **POST /admin/billing/plans** - Create plan (admin)
  - Request: `{name, seats, price, billingCycle: MONTHLY|YEARLY, features: [...]}`
  - Response: `SubscriptionPlanResponse`
  - **Event:** `PlanCreated`
  - **Permissions:** Super-Admin
  - **Acceptance:** Plan created; available for purchase

#### Subscription Management
- **POST /orgs/{orgId}/subscription** - Purchase subscription
  - Request: `{planId, paymentMethodId?}` (mock payment flow)
  - Response: `SubscriptionResponse`
  - **Event:** `SubscriptionCreated`
  - **Permissions:** Org Owner
  - **Acceptance:** 
    - Subscription created
    - Seats allocated
    - Mock payment processed
    - Invoice generated

- **GET /orgs/{orgId}/subscription** - Get subscription
  - Response: `SubscriptionResponse`
  - **Permissions:** Org Owner, Admin, or Billing Viewer
  - **Acceptance:** Returns subscription with plan, seats, billing info

- **PUT /orgs/{orgId}/subscription** - Update subscription (upgrade/downgrade)
  - Request: `{planId}`
  - Response: `SubscriptionResponse`
  - **Event:** `SubscriptionUpdated`
  - **Permissions:** Org Owner
  - **Acceptance:** Subscription updated; prorated billing calculated

#### Invoice Management
- **GET /orgs/{orgId}/invoices** - List invoices
  - Response: `List<InvoiceResponse>`
  - **Permissions:** Org Owner or Billing Viewer
  - **Acceptance:** Returns all invoices for org

- **GET /invoices/{id}** - Get invoice details
  - Response: `InvoiceResponse` (with line items, payment status)
  - **Permissions:** Org Owner or Billing Viewer
  - **Acceptance:** Returns invoice with payment history

#### Payment Webhook
- **POST /billing/webhook** - Payment webhook (Stripe/Razorpay)
  - Request: `{event: payment.succeeded|payment.failed, invoiceId, amount, transactionId}`
  - Response: `{processed: true}`
  - **Event:** `PaymentSucceeded` or `PaymentFailed`
  - **Permissions:** Webhook signature validation
  - **Acceptance:** 
    - Invoice status updated
    - Payment record created
    - Event emitted

#### Admin Billing Operations
- **POST /admin/invoices/{id}/retry** - Retry payment
  - Response: `{retried: true}`
  - **Permissions:** Super-Admin
  - **Acceptance:** Payment retry initiated

- **POST /admin/invoices/{id}/mark-paid** - Mark invoice as paid
  - Request: `{amount, transactionId?}`
  - Response: `InvoiceResponse`
  - **Event:** `PaymentSucceeded`
  - **Permissions:** Super-Admin
  - **Acceptance:** Invoice marked as paid; payment record created

- **POST /admin/orgs/{orgId}/force-invoice** - Force invoice generation
  - Response: `InvoiceResponse`
  - **Event:** `InvoiceCreated`
  - **Permissions:** Super-Admin
  - **Acceptance:** Invoice generated immediately

#### Background Jobs
- **Invoice Generator:** Runs periodically, checks `next_billing_at <= now()`, creates invoice
  - **Event:** `InvoiceCreated`
  - **Acceptance:** Invoice created when subscription renewal due

### Domain Events
- `PlanCreated` - New subscription plan created
- `SubscriptionCreated` - New subscription purchased
- `SubscriptionUpdated` - Subscription upgraded/downgraded
- `InvoiceCreated` - Invoice generated (background job or admin)
- `PaymentSucceeded` - Payment completed
- `PaymentFailed` - Payment failed

### Permissions / RBAC
- **Purchase/manage subscription:** Only Owner
- **View subscription/invoices:** Owner, Admin, or Billing Viewer
- **Admin operations:** Super-Admin only

### Acceptance Criteria
- ✅ Invoice generator creates invoice when `next_billing_at <= now()` in tests
- ✅ Payment webhook updates invoice state and emits `PaymentSucceeded`
- ✅ Super-admin can force invoice or mark paid
- ✅ Seat allocation matches subscription plan
- ✅ Prorated billing calculated on upgrade/downgrade

---

## 10. Search & Recommendation Service (search-worker)

**Port:** N/A (Background worker)  
**Personas:** Candidate (consumer), Org Owner (visibility), Super-Admin (monitoring)

### Use Cases / APIs

#### Search Endpoints (via BFF or direct)
- **GET /search/jobs** - Search jobs
  - Query: `?query=software engineer&location=remote&skills=java&page=0&size=20`
  - Response: `Page<JobResponse>`
  - **Permissions:** Public (published jobs)
  - **Acceptance:** 
    - Full-text search on title/description
    - Filters: location, skills, salary range
    - Results ranked by relevance

- **GET /search/candidates** - Search candidates (for employers)
  - Query: `?skills=java&experience=5&location=remote&page=0&size=20`
  - Response: `Page<CandidateProfileResponse>`
  - **Permissions:** Authenticated (org users)
  - **Acceptance:** Returns matching candidate profiles

#### Event Consumption
- **JobPublished** → Index job in search
- **JobUpdated** → Re-index job
- **ProfileUpdated** → Re-index candidate profile

#### Background Processing
- **Indexing:** Consumes Kafka events, updates search index (Elasticsearch or Postgres tsvector)
- **Recommendation Generation:** Batch job to generate personalized recommendations

### Domain Events Consumed
- `JobPublished` - Index new job
- `JobUpdated` - Re-index job
- `ProfileUpdated` - Re-index candidate profile

### Permissions
- **Public search:** Jobs searchable by anyone (published only)
- **Candidate search:** Requires authentication (org users only)
- **Personalized recommendations:** Requires authentication

### Acceptance Criteria
- ✅ After `JobPublished`, search returns the job within eventual consistency window (tests)
- ✅ Full-text search works on job title and description
- ✅ Filters (location, skills, salary) work correctly
- ✅ Search index updated on job/profile updates
- ✅ Fallback to Postgres tsvector if Elasticsearch unavailable

---

## 11. Admin Read Models & Analytics

**Personas:** Super-Admin, Org Owner

### Use Cases / APIs

#### Admin Dashboard
- **GET /admin/orgs/summary** - Get org summary (materialized view)
  - Response: `{totalOrgs: 150, activeOrgs: 120, totalSeats: 5000, usedSeats: 3200, ...}`
  - **Permissions:** Super-Admin
  - **Acceptance:** Returns aggregated metrics from `admin_org_summary` materialized view

- **GET /admin/billing/metrics** - Get billing metrics
  - Query: `?from=2024-01-01&to=2024-12-31`
  - Response: `{mrr: 50000, arr: 600000, churn: 0.05, newSubscriptions: 20, ...}`
  - **Permissions:** Super-Admin
  - **Acceptance:** Returns MRR, ARR, churn, new subscriptions

#### Audit Logs
- **GET /admin/audit** - Get audit logs
  - Query: `?resource=org&resourceId=...&action=INVITE&from=...&to=...&page=0&size=20`
  - Response: `Page<AuditLogResponse>`
  - **Permissions:** Super-Admin
  - **Acceptance:** Returns filtered audit logs

#### Seat Reconciliation
- **GET /admin/seats/reconciliation** - Get seat reconciliation
  - Response: `List<SeatReconciliationResponse>` (from materialized view)
  - **Permissions:** Super-Admin
  - **Acceptance:** Returns seat usage vs purchased from `seat_reconciliation` view

### Materialized Views
- **admin_org_summary:** Aggregated org metrics (total orgs, seats, subscriptions)
- **seat_reconciliation:** Seat usage reconciliation (purchased vs used per org)

### Events Audited
All billing and org events should be audited:
- Subscription changes
- Role changes
- Invite actions
- Org suspensions

### Acceptance Criteria
- ✅ Admin can view materialized view; data aligns with test seed actions
- ✅ Audit logs capture all state-changing actions
- ✅ Seat reconciliation shows accurate usage vs purchased
- ✅ Billing metrics calculate MRR/ARR correctly

---

## Cross-Service Non-Functional Rules

### Invite Tokens
- **Single-use:** Token invalidated after acceptance
- **Expiry:** 7 days from generation
- **Validation:** Server-side validation on accept endpoint

### Seat Enforcement
- **Server-side check:** `seats_used <= seats_purchased` on:
  - Invite creation (if `seat_consumed=true`)
  - User creation/activation
- **Enforcement:** API returns 403 if seat limit exceeded

### Audit Logging
- **All state-changing actions** write to `audit_log`:
  - Subscription changes
  - Role changes
  - Invite actions
  - Org suspensions
- **Fields:** `resource_type`, `resource_id`, `action`, `actor_id`, `timestamp`, `metadata`

### RBAC Enforcement
- **JWT claims:** Include `accountId`, `orgId`, `role`
- **Org-scoped endpoints:** Validate `orgId` claim matches resource `orgId`
- **Role hierarchy:** OWNER > ADMIN > HR_MANAGER > RECRUITER > INTERVIEWER > VIEWER
- **Permission checks:** Server-side validation on all endpoints

### Domain Events
- **All state-changing actions** emit domain events
- **Event format:** `{eventId, timestamp, aggregateId, eventType, payload}`
- **Tests must assert:** Events emitted for all state changes

### File Storage
- **Attachments:** Saved to S3/MinIO
- **Metadata:** Stored in DB (URL, size, mimeType, uploadedAt)
- **Resume parsing:** Parsed result stored in `resume_parsed` JSON column

### Search
- **Primary:** Elasticsearch/OpenSearch
- **Fallback:** Postgres tsvector (if Elasticsearch unavailable)
- **Eventual consistency:** Search index updated within 5 seconds of event

### Privacy (GDPR)
- **Account deletion:** PII anonymized, audit logs kept
- **Data export:** Users can request data export
- **Consent logs:** Track consent for data processing

---

## Implementation Checklist

### Phase 1: Core Services ✅
- [x] Auth Service - Registration, Login, Token management
- [x] Organization Service - Org CRUD, Invite management
- [x] Job Service - Job CRUD, Publishing, Search
- [x] Application Service - Application lifecycle

### Phase 2: Extended Services ✅
- [x] Screening Service - Assessment management
- [x] Interview Service - Interview scheduling
- [x] Notification Service - Event-driven notifications
- [x] Billing Service - Subscription, Invoicing

### Phase 3: Integration & Testing
- [ ] Complete use case implementations
- [ ] Wire controllers to use cases
- [ ] Add business logic validation
- [ ] Implement domain events
- [ ] Add RBAC enforcement
- [ ] Create integration tests per persona
- [ ] Test cross-service workflows

### Phase 4: Search & Analytics
- [ ] Search worker implementation
- [ ] Elasticsearch/Postgres tsvector integration
- [ ] Materialized views refresh
- [ ] Admin dashboard endpoints

---

This specification serves as the **implementation and testing checklist** for all services.

