# Employer Persona (Raj & Priya) - API Documentation

This document lists all APIs available for the **Employer** persona, covering both **Org Owner** (parent persona) and **Org HR** (child persona) workflows, tested and verified on the Xpurt Connect backend.

## Overview

The Employer persona represents two types of users:

1. **Org Owner (Parent Persona - "Raj")**: The initial organization user who:
   - Registers as an employer
   - Creates and manages the organization
   - Purchases subscriptions and manages seats
   - Invites HR users and team members
   - Has full access to all organization features

2. **Org HR (Child Persona - "Priya")**: Invited organization users who:
   - Accept organization invites
   - Manage job postings and applications
   - Conduct interviews and provide feedback
   - Have limited permissions based on their role

---

## 1. Authentication & Identity

### 1.1 Register as Employer

**Endpoint:** `POST /auth/register`

**Description:** Register a new employer account (can be Org Owner or HR)

**Request Body:**
```json
{
  "email": "raj@techcorp.com",
  "password": "SecurePassword123!",
  "type": "EMPLOYER"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "accountId": "uuid",
    "accessToken": "jwt-token",
    "refreshToken": "refresh-token",
    "type": "EMPLOYER"
  }
}
```

**Status Codes:**
- `201 Created` - Registration successful
- `400 Bad Request` - Invalid input or email already exists
- `500 Internal Server Error` - Server error

---

### 1.2 Login

**Endpoint:** `POST /auth/login`

**Description:** Authenticate and receive JWT tokens

**Request Body:**
```json
{
  "email": "raj@techcorp.com",
  "password": "SecurePassword123!"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "accessToken": "jwt-token",
    "refreshToken": "refresh-token",
    "expiresIn": 3600
  }
}
```

**Status Codes:**
- `200 OK` - Login successful
- `401 Unauthorized` - Invalid credentials
- `500 Internal Server Error` - Server error

---

### 1.3 Get Account Info

**Endpoint:** `GET /auth/me`

**Description:** Get current authenticated user's account information

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "email": "raj@techcorp.com",
    "type": "EMPLOYER",
    "active": true,
    "createdAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `500 Internal Server Error` - Server error

---

### 1.4 Accept Organization Invite

**Endpoint:** `POST /auth/invite/accept`

**Description:** Accept an organization invite using the invite token (for HR users)

**Request Body:**
```json
{
  "token": "invite-token-from-email",
  "password": "SecurePassword123!"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "orgId": "uuid",
    "orgName": "TechCorp",
    "role": "HR_MANAGER",
    "accessToken": "jwt-token",
    "refreshToken": "refresh-token"
  }
}
```

**Status Codes:**
- `200 OK` - Invite accepted successfully
- `400 Bad Request` - Invalid token or token expired
- `401 Unauthorized` - Invalid credentials
- `404 Not Found` - Invite not found
- `500 Internal Server Error` - Server error

---

## 2. Organization Management (Org Owner Only)

### 2.1 Create Organization

**Endpoint:** `POST /orgs`

**Description:** Create a new organization (Org Owner becomes owner automatically)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "TechCorp",
  "domain": "techcorp.com",
  "website": "https://techcorp.com",
  "industry": "Technology",
  "size": "SMALL",
  "city": "San Francisco",
  "state": "CA",
  "country": "USA",
  "postalCode": "94105"
}
```

**Field Descriptions:**
- `name` (String, required) - Organization name
- `domain` (String, optional) - Organization domain
- `website` (String, optional) - Organization website URL
- `industry` (String, optional) - Industry sector
- `size` (Enum, optional) - Organization size: `STARTUP`, `SMALL`, `MEDIUM`, `LARGE`, `ENTERPRISE`
- `city` (String, optional) - City
- `state` (String, optional) - State/Province
- `country` (String, optional) - Country
- `postalCode` (String, optional) - Postal/ZIP code

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "TechCorp",
    "domain": "techcorp.com",
    "website": "https://techcorp.com",
    "industry": "Technology",
    "size": "SMALL",
    "active": true,
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Organization created successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `500 Internal Server Error` - Server error

**Note:** The creator automatically becomes an `org_user` with `OWNER` role.

---

### 2.2 Get Organization Details

**Endpoint:** `GET /orgs/{orgId}`

**Description:** Get organization details (accessible to all org users)

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "TechCorp",
    "domain": "techcorp.com",
    "website": "https://techcorp.com",
    "industry": "Technology",
    "size": "SMALL",
    "active": true,
    "subscription": {
      "planId": "uuid",
      "planName": "Professional",
      "seatsPurchased": 10,
      "seatsUsed": 3
    },
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not a member of this organization
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

### 2.3 Update Organization

**Endpoint:** `PUT /orgs/{orgId}`

**Description:** Update organization details (Org Owner or Admin only)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Request Body:**
```json
{
  "name": "TechCorp Inc.",
  "website": "https://www.techcorp.com",
  "industry": "Software Technology"
}
```

**Note:** All fields are optional. Only provided fields will be updated.

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "TechCorp Inc.",
    "website": "https://www.techcorp.com",
    "industry": "Software Technology",
    "updatedAt": "2024-01-02T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Organization updated successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to update this organization
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

## 3. Organization User Management

### 3.1 Invite Organization User

**Endpoint:** `POST /orgs/{orgId}/invite`

**Description:** Invite a user to join the organization (Org Owner or Admin only)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Request Body:**
```json
{
  "accountId": "uuid",
  "email": "priya@techcorp.com",
  "role": "HR_MANAGER",
  "permissions": {
    "canManageJobs": true,
    "canViewApplications": true,
    "canScheduleInterviews": true
  }
}
```

**Field Descriptions:**
- `accountId` (UUID, required) - Account ID of the user to invite (must exist)
- `email` (String, required) - Email address of the user
- `role` (Enum, required) - Role: `OWNER`, `ADMIN`, `HR_MANAGER`, `RECRUITER`, `INTERVIEWER`, `VIEWER`
- `permissions` (Object, optional) - Custom permissions object

**Response:**
```json
{
  "success": true,
  "data": {
    "orgUserId": "uuid",
    "inviteToken": "invite-token-string",
    "expiresAt": "2024-01-08T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - User invited successfully
- `400 Bad Request` - Invalid input or user already in organization
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to invite users
- `404 Not Found` - Organization or account not found
- `409 Conflict` - User already exists in organization
- `500 Internal Server Error` - Server error

**Notes:**
- Invite token expires after 7 days
- Token is single-use
- Seat enforcement: cannot exceed `seats_purchased`
- Email notification sent with invite link (mocked in development)

---

### 3.2 List Organization Users

**Endpoint:** `GET /orgs/{orgId}/users`

**Description:** Get list of all users in the organization

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "accountId": "uuid",
      "email": "raj@techcorp.com",
      "role": "OWNER",
      "permissions": {},
      "seatConsumed": true,
      "joinedAt": "2024-01-01T00:00:00Z",
      "createdAt": "2024-01-01T00:00:00Z"
    },
    {
      "id": "uuid",
      "accountId": "uuid",
      "email": "priya@techcorp.com",
      "role": "HR_MANAGER",
      "permissions": {},
      "seatConsumed": true,
      "joinedAt": "2024-01-02T00:00:00Z",
      "createdAt": "2024-01-02T00:00:00Z"
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not a member of this organization
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

### 3.3 Update Organization User Role

**Endpoint:** `PUT /orgs/{orgId}/users/{userId}`

**Description:** Update an organization user's role or permissions (Org Owner or Admin only)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID
- `userId` (UUID) - Organization user ID

**Request Body:**
```json
{
  "role": "RECRUITER",
  "permissions": {
    "canManageJobs": true,
    "canViewApplications": true
  }
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "role": "RECRUITER",
    "permissions": {
      "canManageJobs": true,
      "canViewApplications": true
    },
    "updatedAt": "2024-01-03T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - User role updated successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to update users
- `404 Not Found` - Organization or user not found
- `500 Internal Server Error` - Server error

---

### 3.4 Remove Organization User

**Endpoint:** `DELETE /orgs/{orgId}/users/{userId}`

**Description:** Remove a user from the organization (Org Owner or Admin only)

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID
- `userId` (UUID) - Organization user ID

**Response:**
```json
{
  "success": true,
  "message": "User removed from organization successfully"
}
```

**Status Codes:**
- `200 OK` - User removed successfully
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to remove users
- `404 Not Found` - Organization or user not found
- `500 Internal Server Error` - Server error

**Note:** If the user had `seatConsumed=true`, the seat is freed.

---

## 4. Job Posting Management

### 4.1 Create Job Posting

**Endpoint:** `POST /jobs/orgs/{orgId}/jobs`

**Description:** Create a new job posting (draft status)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Request Body:**
```json
{
  "title": "Senior Software Engineer",
  "description": "We are looking for an experienced software engineer to join our team. Must have 5+ years of experience with Java and Spring Boot.",
  "requirements": "5+ years of experience with Java and Spring Boot. Experience with microservices architecture.",
  "responsibilities": "Design and develop scalable applications. Collaborate with cross-functional teams.",
  "location": "San Francisco, CA",
  "remoteType": "HYBRID",
  "employmentType": "FULL_TIME",
  "salaryMin": 120000,
  "salaryMax": 180000,
  "currency": "USD",
  "tags": ["Java", "Spring Boot", "Microservices"],
  "requiredSkillIds": ["uuid1", "uuid2"]
}
```

**Field Descriptions:**
- `title` (String, required) - Job title
- `description` (String, required) - Job description
- `requirements` (String, optional) - Job requirements
- `responsibilities` (String, optional) - Job responsibilities
- `location` (String, optional) - Job location
- `remoteType` (Enum, optional) - Remote type: `REMOTE`, `HYBRID`, `ONSITE`
- `employmentType` (Enum, required) - Employment type: `FULL_TIME`, `PART_TIME`, `CONTRACT`, `INTERNSHIP`
- `salaryMin` (Integer, optional) - Minimum salary
- `salaryMax` (Integer, optional) - Maximum salary
- `currency` (String, optional) - Currency code (default: "USD")
- `tags` (Array[String], optional) - Job tags
- `requiredSkillIds` (Array[UUID], optional) - Required skill IDs

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "orgId": "uuid",
    "title": "Senior Software Engineer",
    "description": "We are looking for...",
    "status": "DRAFT",
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Job created successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to create jobs for this organization
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

### 4.2 Update Job Posting

**Endpoint:** `PUT /jobs/orgs/{orgId}/jobs/{jobId}`

**Description:** Update an existing job posting

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID
- `jobId` (UUID) - Job posting ID

**Request Body:**
```json
{
  "title": "Senior Software Engineer - Updated",
  "description": "Updated description",
  "salaryMax": 200000
}
```

**Note:** All fields are optional. Only provided fields will be updated.

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "title": "Senior Software Engineer - Updated",
    "description": "Updated description",
    "salaryMax": 200000,
    "updatedAt": "2024-01-02T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Job updated successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to update this job
- `404 Not Found` - Job not found
- `500 Internal Server Error` - Server error

---

### 4.3 Publish Job Posting

**Endpoint:** `POST /jobs/orgs/{orgId}/jobs/{jobId}/publish`

**Description:** Publish a job posting (makes it visible to candidates)

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID
- `jobId` (UUID) - Job posting ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "status": "PUBLISHED",
    "publishedAt": "2024-01-01T10:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Job published successfully
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to publish this job
- `404 Not Found` - Job not found
- `500 Internal Server Error` - Server error

**Note:** Publishing a job emits a `JobPublished` event and triggers search indexing.

---

### 4.4 Get Job Details

**Endpoint:** `GET /jobs/{jobId}`

**Description:** Get detailed information about a job posting

**Headers:**
```
Authorization: Bearer {accessToken} (optional - public for published jobs)
```

**Path Parameters:**
- `jobId` (UUID) - Job posting ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "orgId": "uuid",
    "title": "Senior Software Engineer",
    "description": "We are looking for...",
    "requirements": "5+ years of experience...",
    "location": "San Francisco, CA",
    "remoteType": "HYBRID",
    "employmentType": "FULL_TIME",
    "salaryMin": 120000,
    "salaryMax": 180000,
    "status": "PUBLISHED",
    "publishedAt": "2024-01-01T10:00:00Z",
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `404 Not Found` - Job not found
- `500 Internal Server Error` - Server error

**Note:** Published jobs are publicly accessible. Draft jobs require organization membership.

---

## 5. Application Management

### 5.1 View Applications for Job

**Endpoint:** `GET /applications/orgs/{orgId}/jobs/{jobId}/applications`

**Description:** Get all applications for a specific job posting

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID
- `jobId` (UUID) - Job posting ID

**Query Parameters:**
- `page` (Integer, default: 0) - Page number
- `size` (Integer, default: 20) - Page size
- `status` (String, optional) - Filter by status: `APPLIED`, `SCREENING`, `SHORTLISTED`, `ASSESSMENT`, `INTERVIEW`, `OFFERED`, `HIRED`, `REJECTED`, `WITHDRAWN`

**Example Request:**
```
GET /applications/orgs/{orgId}/jobs/{jobId}/applications?page=0&size=20&status=SCREENING
```

**Response:**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid",
        "jobPostingId": "uuid",
        "jobTitle": "Senior Software Engineer",
        "candidateProfileId": "uuid",
        "candidateName": "Alice Johnson",
        "resumeUrl": "https://example.com/resume.pdf",
        "coverLetter": "I am very interested...",
        "status": "SCREENING",
        "appliedAt": "2024-01-01T00:00:00Z",
        "updatedAt": "2024-01-02T00:00:00Z"
      }
    ],
    "totalElements": 25,
    "totalPages": 2,
    "size": 20,
    "number": 0
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to view applications for this job
- `404 Not Found` - Job not found
- `500 Internal Server Error` - Server error

---

### 5.2 Update Application Status

**Endpoint:** `PATCH /applications/{appId}/status`

**Description:** Update the status of a job application

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `appId` (UUID) - Application ID

**Request Body:**
```json
{
  "status": "SHORTLISTED",
  "notes": "Candidate has strong technical background. Moving to interview phase."
}
```

**Field Descriptions:**
- `status` (Enum, required) - New status: `APPLIED`, `SCREENING`, `SHORTLISTED`, `ASSESSMENT`, `INTERVIEW`, `OFFERED`, `HIRED`, `REJECTED`, `WITHDRAWN`
- `notes` (String, optional) - Internal notes about the status change

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "status": "SHORTLISTED",
    "statusHistory": [
      {
        "status": "APPLIED",
        "changedAt": "2024-01-01T00:00:00Z"
      },
      {
        "status": "SCREENING",
        "changedAt": "2024-01-02T00:00:00Z"
      },
      {
        "status": "SHORTLISTED",
        "changedAt": "2024-01-03T00:00:00Z",
        "notes": "Candidate has strong technical background..."
      }
    ],
    "updatedAt": "2024-01-03T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Application status updated successfully
- `400 Bad Request` - Invalid input or invalid status transition
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to update this application
- `404 Not Found` - Application not found
- `500 Internal Server Error` - Server error

**Note:** Status changes emit `ApplicationStatusChanged` events and trigger notifications.

---

## 6. Screening & Assessments

### 6.1 Create Assessment

**Endpoint:** `POST /assessments`

**Description:** Create an assessment template for the organization

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Request Body:**
```json
{
  "orgId": "uuid",
  "title": "Java & Spring Boot Assessment",
  "description": "Technical assessment for Java developers",
  "type": "MCQ",
  "durationMinutes": 60,
  "passingScore": 70.0,
  "autoGrade": true,
  "questions": [
    {
      "id": "q1",
      "question": "What is Spring Boot?",
      "type": "MCQ",
      "options": ["A framework", "A library", "A language", "An IDE"],
      "correctAnswer": "A framework",
      "points": 10
    },
    {
      "id": "q2",
      "question": "Explain dependency injection.",
      "type": "ESSAY",
      "points": 20
    }
  ]
}
```

**Field Descriptions:**
- `orgId` (UUID, required) - Organization ID
- `title` (String, required) - Assessment title
- `description` (String, optional) - Assessment description
- `type` (Enum, required) - Assessment type: `MCQ`, `ESSAY`, `CODING`, `MIXED`
- `durationMinutes` (Integer, optional) - Time limit in minutes
- `passingScore` (Double, optional) - Minimum passing score (0-100)
- `autoGrade` (Boolean, optional) - Whether to auto-grade (default: false)
- `questions` (Array, required) - Array of question objects

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "orgId": "uuid",
    "title": "Java & Spring Boot Assessment",
    "type": "MCQ",
    "durationMinutes": 60,
    "passingScore": 70.0,
    "autoGrade": true,
    "questionCount": 2,
    "createdAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Assessment created successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to create assessments for this organization
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

### 6.2 Get Assessments for Organization

**Endpoint:** `GET /assessments/orgs/{orgId}`

**Description:** Get all assessments for an organization

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "title": "Java & Spring Boot Assessment",
      "type": "MCQ",
      "durationMinutes": 60,
      "passingScore": 70.0,
      "questionCount": 10,
      "createdAt": "2024-01-01T00:00:00Z"
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to view assessments for this organization
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

### 6.3 Assign Assessment to Application

**Endpoint:** `POST /assessments/applications/{appId}/assign`

**Description:** Assign an assessment to a job application

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `appId` (UUID) - Job application ID

**Request Body:**
```json
{
  "assessmentId": "uuid",
  "required": true,
  "dueDate": "2024-01-15T23:59:59Z"
}
```

**Field Descriptions:**
- `assessmentId` (UUID, required) - Assessment ID
- `required` (Boolean, optional) - Whether the assessment is required (default: true)
- `dueDate` (DateTime, optional) - Due date for completion

**Response:**
```json
{
  "success": true,
  "message": "Assessment assigned successfully"
}
```

**Status Codes:**
- `201 Created` - Assessment assigned successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to assign assessments
- `404 Not Found` - Application or assessment not found
- `500 Internal Server Error` - Server error

**Note:** Assignment emits `AssessmentAssigned` event and triggers notification to candidate.

---

## 7. Interview Management

### 7.1 Schedule Interview

**Endpoint:** `POST /interviews/applications/{appId}`

**Description:** Schedule an interview for a job application

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `appId` (UUID) - Job application ID

**Request Body:**
```json
{
  "roundNumber": 1,
  "type": "VIDEO",
  "scheduledAt": "2024-01-15T10:00:00Z",
  "durationMinutes": 60,
  "notes": "Technical interview focusing on Java and Spring Boot",
  "interviewerId": "uuid"
}
```

**Field Descriptions:**
- `roundNumber` (Integer, required) - Interview round number
- `type` (Enum, required) - Interview type: `VIDEO`, `PHONE`, `ONSITE`
- `scheduledAt` (DateTime, required) - Scheduled date and time
- `durationMinutes` (Integer, required) - Interview duration in minutes
- `notes` (String, optional) - Interview notes
- `interviewerId` (UUID, optional) - Interviewer account ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "jobApplicationId": "uuid",
    "roundNumber": 1,
    "type": "VIDEO",
    "scheduledAt": "2024-01-15T10:00:00Z",
    "durationMinutes": 60,
    "joinUrl": "https://meet.example.com/interview-123",
    "meetingId": "interview-123",
    "status": "SCHEDULED",
    "notes": "Technical interview focusing on Java and Spring Boot",
    "createdAt": "2024-01-10T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Interview scheduled successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to schedule interviews
- `404 Not Found` - Application not found
- `500 Internal Server Error` - Server error

**Note:** Scheduling emits `InterviewScheduled` event and triggers notification to candidate with calendar invite (ICS).

---

### 7.2 Get Interview Details

**Endpoint:** `GET /interviews/{interviewId}`

**Description:** Get detailed information about an interview

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `interviewId` (UUID) - Interview ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "jobApplicationId": "uuid",
    "roundNumber": 1,
    "type": "VIDEO",
    "scheduledAt": "2024-01-15T10:00:00Z",
    "durationMinutes": 60,
    "joinUrl": "https://meet.example.com/interview-123",
    "meetingId": "interview-123",
    "interviewerId": "uuid",
    "status": "SCHEDULED",
    "notes": "Technical interview",
    "createdAt": "2024-01-10T00:00:00Z",
    "updatedAt": "2024-01-10T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to view this interview
- `404 Not Found` - Interview not found
- `500 Internal Server Error` - Server error

---

### 7.3 Get Interviews for Application

**Endpoint:** `GET /interviews/applications/{appId}`

**Description:** Get all interviews for a specific application

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `appId` (UUID) - Job application ID

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "roundNumber": 1,
      "type": "VIDEO",
      "scheduledAt": "2024-01-15T10:00:00Z",
      "status": "SCHEDULED"
    },
    {
      "id": "uuid",
      "roundNumber": 2,
      "type": "ONSITE",
      "scheduledAt": "2024-01-20T14:00:00Z",
      "status": "COMPLETED"
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to view interviews for this application
- `404 Not Found` - Application not found
- `500 Internal Server Error` - Server error

---

### 7.4 Get My Interviews (Interviewer)

**Endpoint:** `GET /interviews/my`

**Description:** Get all interviews assigned to the current user (as interviewer)

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "jobApplicationId": "uuid",
      "candidateName": "Alice Johnson",
      "roundNumber": 1,
      "type": "VIDEO",
      "scheduledAt": "2024-01-15T10:00:00Z",
      "status": "SCHEDULED"
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `500 Internal Server Error` - Server error

---

### 7.5 Submit Interview Feedback

**Endpoint:** `POST /interviews/{interviewId}/feedback`

**Description:** Submit feedback for an interview (by interviewer)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `interviewId` (UUID) - Interview ID

**Request Body:**
```json
{
  "overallRating": 4,
  "technicalRating": 5,
  "communicationRating": 4,
  "culturalFitRating": 5,
  "strengths": "Strong technical skills, good problem-solving approach",
  "weaknesses": "Could improve communication during technical explanations",
  "recommendation": "STRONG_HIRE",
  "comments": "Candidate demonstrated excellent knowledge of Spring Boot and microservices architecture."
}
```

**Field Descriptions:**
- `overallRating` (Integer, optional) - Overall rating (1-5, required by database constraint)
- `technicalRating` (Integer, optional) - Technical skills rating (1-5)
- `communicationRating` (Integer, optional) - Communication skills rating (1-5)
- `culturalFitRating` (Integer, optional) - Cultural fit rating (1-5)
- `strengths` (String, optional) - Candidate strengths
- `weaknesses` (String, optional) - Areas for improvement
- `recommendation` (Enum, optional) - Recommendation: `STRONG_HIRE`, `HIRE`, `MAYBE`, `NO_HIRE`
- `comments` (String, optional) - Additional comments/notes

**Note:** `interviewerId` is automatically set from the authenticated user, so it does not need to be included in the request body.

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "interviewId": "uuid",
    "rating": 8,
    "recommendation": "STRONG_HIRE",
    "submittedAt": "2024-01-15T11:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Feedback submitted successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to submit feedback for this interview
- `404 Not Found` - Interview not found
- `500 Internal Server Error` - Server error

**Note:** Feedback submission emits `FeedbackSubmitted` event.

---

## 8. Billing & Subscription (Org Owner Only)

### 8.1 Get Subscription Plans

**Endpoint:** `GET /billing/plans`

**Description:** Get available subscription plans

**Headers:**
```
Authorization: Bearer {accessToken} (optional - can be public)
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "name": "Starter",
      "description": "Perfect for small teams",
      "pricePerSeatMonthly": 29.99,
      "currency": "USD",
      "features": ["5 job postings", "Basic support"]
    },
    {
      "id": "uuid",
      "name": "Professional",
      "description": "For growing companies",
      "pricePerSeatMonthly": 49.99,
      "currency": "USD",
      "features": ["Unlimited job postings", "Priority support", "Advanced analytics"]
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `500 Internal Server Error` - Server error

---

### 8.2 Purchase Subscription

**Endpoint:** `POST /billing/orgs/{orgId}/subscription`

**Description:** Purchase a subscription plan for the organization (Org Owner only)

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Request Body:**
```json
{
  "planId": "uuid",
  "seats": 10,
  "billingCycle": "MONTHLY"
}
```

**Field Descriptions:**
- `planId` (UUID, required) - Subscription plan ID
- `seats` (Integer, required) - Number of seats to purchase
- `billingCycle` (Enum, required) - Billing cycle: `MONTHLY`, `ANNUALLY`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "orgId": "uuid",
    "planId": "uuid",
    "planName": "Professional",
    "seatsPurchased": 10,
    "billingCycle": "MONTHLY",
    "status": "ACTIVE",
    "startDate": "2024-01-01T00:00:00Z",
    "nextBillingAt": "2024-02-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Subscription purchased successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to purchase subscription (Org Owner only)
- `404 Not Found` - Organization or plan not found
- `500 Internal Server Error` - Server error

**Note:** Purchase triggers payment processing (mocked) and emits `SubscriptionCreated` event.

---

### 8.3 Get Organization Subscription

**Endpoint:** `GET /billing/orgs/{orgId}/subscription`

**Description:** Get current subscription details for the organization

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "orgId": "uuid",
    "planId": "uuid",
    "planName": "Professional",
    "seatsPurchased": 10,
    "seatsUsed": 3,
    "billingCycle": "MONTHLY",
    "status": "ACTIVE",
    "startDate": "2024-01-01T00:00:00Z",
    "nextBillingAt": "2024-02-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to view subscription
- `404 Not Found` - Organization or subscription not found
- `500 Internal Server Error` - Server error

---

### 8.4 Get Invoices

**Endpoint:** `GET /billing/orgs/{orgId}/invoices`

**Description:** Get all invoices for the organization

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `orgId` (UUID) - Organization ID

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "orgId": "uuid",
      "invoiceNumber": "INV-2024-001",
      "amount": 499.90,
      "taxAmount": 49.99,
      "totalAmount": 549.89,
      "currency": "USD",
      "status": "PAID",
      "dueDate": "2024-02-01T00:00:00Z",
      "paidAt": "2024-01-25T00:00:00Z",
      "createdAt": "2024-01-01T00:00:00Z"
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to view invoices
- `404 Not Found` - Organization not found
- `500 Internal Server Error` - Server error

---

## Complete Workflow Examples

### Org Owner (Raj) - Complete Workflow

1. **Register as Employer**
   ```
   POST /auth/register
   → Receive accessToken
   ```

2. **Login**
   ```
   POST /auth/login
   → Receive accessToken
   ```

3. **Create Organization**
   ```
   POST /orgs
   → Organization created, Raj becomes OWNER
   ```

4. **Purchase Subscription**
   ```
   GET /billing/plans
   → View available plans
   POST /billing/orgs/{orgId}/subscription
   → Purchase subscription with seats
   ```

5. **Invite HR User**
   ```
   POST /orgs/{orgId}/invite
   → Generate invite token for Priya
   ```

6. **Create Job Posting**
   ```
   POST /jobs/orgs/{orgId}/jobs
   → Job created in DRAFT status
   ```

7. **Publish Job**
   ```
   POST /jobs/orgs/{orgId}/jobs/{jobId}/publish
   → Job published and visible to candidates
   ```

8. **View Applications**
   ```
   GET /applications/orgs/{orgId}/jobs/{jobId}/applications
   → View all applicants
   ```

9. **Update Application Status**
   ```
   PATCH /applications/{appId}/status
   → Move candidate to next stage
   ```

10. **Create Assessment**
    ```
    POST /assessments
    → Create assessment template
    ```

11. **Assign Assessment**
    ```
    POST /assessments/applications/{appId}/assign
    → Assign assessment to candidate
    ```

12. **Schedule Interview**
    ```
    POST /interviews/applications/{appId}
    → Schedule interview with candidate
    ```

13. **View Invoices**
    ```
    GET /billing/orgs/{orgId}/invoices
    → View billing history
    ```

---

### Org HR (Priya) - Complete Workflow

1. **Register Account** (if not already registered)
   ```
   POST /auth/register
   → Create account
   ```

2. **Accept Invite**
   ```
   POST /auth/invite/accept
   → Accept organization invite using token
   → Receive accessToken
   ```

3. **Login**
   ```
   POST /auth/login
   → Receive accessToken
   ```

4. **View Organization**
   ```
   GET /orgs/{orgId}
   → View organization details
   ```

5. **Create Job Posting**
   ```
   POST /jobs/orgs/{orgId}/jobs
   → Create job (if has permissions)
   ```

6. **View Applications**
   ```
   GET /applications/orgs/{orgId}/jobs/{jobId}/applications
   → View applicants for job
   ```

7. **Update Application Status**
   ```
   PATCH /applications/{appId}/status
   → Move candidates through pipeline
   ```

8. **Schedule Interview**
   ```
   POST /interviews/applications/{appId}
   → Schedule interview
   ```

9. **Submit Interview Feedback**
   ```
   POST /interviews/{interviewId}/feedback
   → Provide feedback after interview
   ```

10. **View My Interviews**
    ```
    GET /interviews/my
    → View assigned interviews
    ```

---

## Role-Based Permissions

### Org Owner (OWNER)
- ✅ Full access to all organization features
- ✅ Create and manage organization
- ✅ Purchase subscriptions and manage billing
- ✅ Invite and manage all org users
- ✅ All job posting and application management
- ✅ All assessment and interview management

### Org Admin (ADMIN)
- ✅ Most organization management (except billing)
- ✅ Invite and manage org users (except owner)
- ✅ All job posting and application management
- ✅ All assessment and interview management
- ❌ Cannot purchase subscriptions
- ❌ Cannot remove owner

### HR Manager (HR_MANAGER)
- ✅ Create and manage job postings
- ✅ View and manage applications
- ✅ Create and assign assessments
- ✅ Schedule interviews
- ✅ Submit interview feedback
- ❌ Cannot manage organization settings
- ❌ Cannot invite users
- ❌ Cannot access billing

### Recruiter (RECRUITER)
- ✅ Create and manage job postings
- ✅ View applications
- ✅ Update application status
- ✅ Schedule interviews
- ❌ Cannot create assessments
- ❌ Cannot manage organization settings

### Interviewer (INTERVIEWER)
- ✅ View assigned interviews
- ✅ Submit interview feedback
- ✅ View application details for assigned interviews
- ❌ Cannot manage job postings
- ❌ Cannot update application status

### Viewer (VIEWER)
- ✅ View job postings
- ✅ View applications (read-only)
- ❌ Cannot make any changes

---

## Status Codes Reference

- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid input or request
- `401 Unauthorized` - Authentication required or invalid token
- `403 Forbidden` - Not authorized to perform this action
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource conflict (e.g., already exists)
- `500 Internal Server Error` - Server error

---

## Authentication

All endpoints require authentication via JWT token in the `Authorization` header:

```
Authorization: Bearer {accessToken}
```

The access token is obtained from the login endpoint and should be included in all authenticated requests.

---

## Notes

- All timestamps are in ISO 8601 format (UTC)
- All IDs are UUIDs
- Pagination uses 0-based indexing
- Date/time fields use `Instant` type (UTC)
- Currency defaults to "USD" if not specified
- Invite tokens expire after 7 days and are single-use
- Seat enforcement: cannot invite more users than seats purchased
- Role hierarchy: OWNER > ADMIN > HR_MANAGER > RECRUITER > INTERVIEWER > VIEWER

---

**Last Updated:** 2024-11-23  
**Tested On:** xpurt_db_dev (clean database)  
**All APIs Verified:** ✅

