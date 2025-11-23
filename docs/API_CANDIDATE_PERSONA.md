# Candidate Persona (Alice) - API Documentation

This document lists all APIs available for the **Candidate** persona, tested and verified on the Xpurt Connect backend.

## Overview

The Candidate persona represents job seekers who use the platform to:
- Create and manage their professional profile
- Search and apply for jobs
- Complete assessments
- Participate in interviews
- Receive notifications about application status

---

## 1. Authentication & Identity

### 1.1 Register as Candidate

**Endpoint:** `POST /auth/register`

**Description:** Register a new candidate account

**Request Body:**
```json
{
  "email": "alice@example.com",
  "password": "SecurePassword123!",
  "type": "CANDIDATE"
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
    "type": "CANDIDATE"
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
  "email": "alice@example.com",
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
    "email": "alice@example.com",
    "type": "CANDIDATE",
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

## 2. Candidate Profile Management

### 2.1 Create Candidate Profile

**Endpoint:** `POST /candidates`

**Description:** Create a new candidate profile

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Request Body:**
```json
{
  "firstName": "Alice",
  "lastName": "Johnson",
  "bio": "Experienced software engineer with 5+ years in Java and Spring Boot",
  "location": "San Francisco, CA",
  "remotePreference": "HYBRID",
  "salaryMin": 90000,
  "salaryMax": 130000
}
```

**Field Descriptions:**
- `firstName` (String, optional) - First name
- `lastName` (String, optional) - Last name
- `bio` (String, optional) - Professional bio/summary
- `location` (String, optional) - Current location
- `remotePreference` (Enum, optional) - `REMOTE_ONLY`, `HYBRID`, `ONSITE_ONLY`, `FLEXIBLE`
- `salaryMin` (Integer, optional) - Minimum expected salary
- `salaryMax` (Integer, optional) - Maximum expected salary

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "accountId": "uuid",
    "firstName": "Alice",
    "lastName": "Johnson",
    "bio": "Experienced software engineer...",
    "location": "San Francisco, CA",
    "remotePreference": "HYBRID",
    "salaryMin": 90000,
    "salaryMax": 130000,
    "currency": "USD",
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Profile created successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `409 Conflict` - Profile already exists for this account
- `500 Internal Server Error` - Server error

---

### 2.2 Get My Profile

**Endpoint:** `GET /candidates/me`

**Description:** Get the current candidate's own profile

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
    "accountId": "uuid",
    "firstName": "Alice",
    "lastName": "Johnson",
    "bio": "Experienced software engineer...",
    "location": "San Francisco, CA",
    "remotePreference": "HYBRID",
    "salaryMin": 90000,
    "salaryMax": 130000,
    "resumeUrl": "https://example.com/resume.pdf",
    "resumeParsed": {
      "skills": ["Java", "Spring Boot"],
      "experiences": [...],
      "education": [...]
    },
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `404 Not Found` - Profile not found
- `500 Internal Server Error` - Server error

---

### 2.3 Update Profile

**Endpoint:** `PUT /candidates/{id}`

**Description:** Update candidate profile information

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `id` (UUID) - Candidate profile ID

**Request Body:**
```json
{
  "bio": "Updated bio with more experience",
  "salaryMin": 95000,
  "salaryMax": 140000,
  "location": "New York, NY"
}
```

**Note:** All fields are optional. Only provided fields will be updated.

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "firstName": "Alice",
    "lastName": "Johnson",
    "bio": "Updated bio with more experience",
    "location": "New York, NY",
    "salaryMin": 95000,
    "salaryMax": 140000,
    "updatedAt": "2024-01-02T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Profile updated successfully
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to update this profile
- `404 Not Found` - Profile not found
- `500 Internal Server Error` - Server error

---

### 2.4 Upload Resume

**Endpoint:** `POST /candidates/{id}/resume`

**Description:** Upload and parse a resume file

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: multipart/form-data
```

**Path Parameters:**
- `id` (UUID) - Candidate profile ID

**Form Data:**
- `file` (File, required) - Resume file (PDF, DOC, DOCX)
- `fileName` (String, required) - Original file name
- `contentType` (String, required) - MIME type (e.g., "application/pdf")

**Response:**
```json
{
  "success": true,
  "data": {
    "resumeUrl": "https://storage.example.com/resumes/uuid.pdf",
    "resumeParsed": {
      "firstName": "Alice",
      "lastName": "Johnson",
      "email": "alice@example.com",
      "phone": "+1234567890",
      "location": "San Francisco, CA",
      "summary": "Experienced software engineer...",
      "skills": ["Java", "Spring Boot", "PostgreSQL"],
      "experiences": [
        {
          "company": "Tech Corp",
          "title": "Software Engineer",
          "startDate": "2020-01",
          "endDate": "2022-12"
        }
      ],
      "education": [
        {
          "institution": "University",
          "degree": "Bachelor of Science",
          "field": "Computer Science"
        }
      ]
    }
  }
}
```

**Status Codes:**
- `200 OK` - Resume uploaded and parsed successfully
- `400 Bad Request` - Invalid file or missing parameters
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to upload for this profile
- `404 Not Found` - Profile not found
- `500 Internal Server Error` - Server error

---

## 3. Job Search & Application

### 3.1 Search Jobs (Public)

**Endpoint:** `GET /jobs`

**Description:** Search for available job postings (public endpoint, no authentication required)

**Query Parameters:**
- `query` (String, optional) - Search query (searches title, description, requirements)
- `location` (String, optional) - Filter by location
- `remoteType` (String, optional) - Filter by remote type: `REMOTE`, `HYBRID`, `ONSITE`
- `employmentType` (String, optional) - Filter by employment type: `FULL_TIME`, `PART_TIME`, `CONTRACT`, `INTERNSHIP`
- `salaryMin` (Integer, optional) - Minimum salary filter
- `salaryMax` (Integer, optional) - Maximum salary filter
- `page` (Integer, default: 0) - Page number (0-indexed)
- `size` (Integer, default: 20) - Page size

**Example Request:**
```
GET /jobs?query=engineer&location=San Francisco&remoteType=HYBRID&page=0&size=10
```

**Response:**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid",
        "orgId": "uuid",
        "title": "Senior Software Engineer",
        "description": "We are looking for...",
        "location": "San Francisco, CA",
        "remoteType": "HYBRID",
        "employmentType": "FULL_TIME",
        "salaryMin": 120000,
        "salaryMax": 180000,
        "currency": "USD",
        "status": "PUBLISHED",
        "publishedAt": "2024-01-01T00:00:00Z",
        "createdAt": "2024-01-01T00:00:00Z"
      }
    ],
    "totalElements": 50,
    "totalPages": 5,
    "size": 10,
    "number": 0
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `400 Bad Request` - Invalid query parameters
- `500 Internal Server Error` - Server error

---

### 3.2 View Job Details

**Endpoint:** `GET /jobs/{jobId}`

**Description:** Get detailed information about a specific job posting (public endpoint)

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
    "description": "We are looking for an experienced software engineer...",
    "requirements": "5+ years of experience with Java and Spring Boot",
    "responsibilities": "Design and develop scalable applications...",
    "location": "San Francisco, CA",
    "remoteType": "HYBRID",
    "employmentType": "FULL_TIME",
    "salaryMin": 120000,
    "salaryMax": 180000,
    "currency": "USD",
    "status": "PUBLISHED",
    "tags": ["Java", "Spring Boot", "PostgreSQL"],
    "publishedAt": "2024-01-01T00:00:00Z",
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `404 Not Found` - Job not found
- `500 Internal Server Error` - Server error

---

### 3.3 Apply to Job

**Endpoint:** `POST /applications/jobs/{jobId}/apply`

**Description:** Submit a job application

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `jobId` (UUID) - Job posting ID

**Request Body:**
```json
{
  "coverLetter": "I am very interested in this position and believe my experience aligns well with your requirements.",
  "resumeUrl": "https://example.com/resume.pdf"
}
```

**Field Descriptions:**
- `coverLetter` (String, optional) - Cover letter text
- `resumeUrl` (String, optional) - URL to resume file

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "jobPostingId": "uuid",
    "candidateProfileId": "uuid",
    "resumeUrl": "https://example.com/resume.pdf",
    "coverLetter": "I am very interested...",
    "status": "APPLIED",
    "appliedAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-01T00:00:00Z"
  }
}
```

**Status Codes:**
- `201 Created` - Application submitted successfully
- `400 Bad Request` - Invalid input or already applied
- `401 Unauthorized` - Invalid or missing token
- `404 Not Found` - Job not found or profile not found
- `409 Conflict` - Already applied to this job
- `500 Internal Server Error` - Server error

---

### 3.4 View My Applications

**Endpoint:** `GET /applications/my`

**Description:** Get all applications submitted by the current candidate

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Query Parameters:**
- `status` (String, optional) - Filter by status: `APPLIED`, `SCREENING`, `SHORTLISTED`, `ASSESSMENT`, `INTERVIEW`, `OFFERED`, `HIRED`, `REJECTED`, `WITHDRAWN`
- `page` (Integer, default: 0) - Page number
- `size` (Integer, default: 20) - Page size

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
        "orgName": "TechCorp",
        "status": "SCREENING",
        "appliedAt": "2024-01-01T00:00:00Z",
        "updatedAt": "2024-01-02T00:00:00Z"
      }
    ],
    "totalElements": 5,
    "totalPages": 1,
    "size": 20,
    "number": 0
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `500 Internal Server Error` - Server error

---

## 4. Screening & Assessments

### 4.1 Start Assessment Attempt

**Endpoint:** `POST /assessments/{assessmentId}/attempts/start`

**Description:** Start an assessment attempt for a job application

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `assessmentId` (UUID) - Assessment ID

**Query Parameters:**
- `jobApplicationId` (UUID, required) - Job application ID

**Example Request:**
```
POST /assessments/{assessmentId}/attempts/start?jobApplicationId={appId}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "assessmentId": "uuid",
    "jobApplicationId": "uuid",
    "status": "IN_PROGRESS",
    "startedAt": "2024-01-01T10:00:00Z",
    "durationMinutes": 60,
    "questions": [
      {
        "id": "q1",
        "question": "What is Spring Boot?",
        "type": "MCQ",
        "options": ["A framework", "A library", "A language", "An IDE"],
        "points": 10
      }
    ]
  }
}
```

**Status Codes:**
- `201 Created` - Attempt started successfully
- `400 Bad Request` - Invalid input or attempt already exists
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Assessment not assigned to this application
- `404 Not Found` - Assessment or application not found
- `500 Internal Server Error` - Server error

---

### 4.2 Submit Assessment Attempt

**Endpoint:** `POST /assessments/{assessmentId}/attempts/{attemptId}/submit`

**Description:** Submit answers for an assessment attempt

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Path Parameters:**
- `assessmentId` (UUID) - Assessment ID
- `attemptId` (UUID) - Assessment attempt ID

**Request Body:**
```json
{
  "answers": {
    "q1": "A framework",
    "q2": "Option B"
  }
}
```

**Field Descriptions:**
- `answers` (Object, required) - Map of question IDs to answers

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "assessmentId": "uuid",
    "jobApplicationId": "uuid",
    "status": "GRADED",
    "score": 80.0,
    "maxScore": 100.0,
    "startedAt": "2024-01-01T10:00:00Z",
    "submittedAt": "2024-01-01T10:45:00Z",
    "gradedAt": "2024-01-01T10:45:00Z",
    "feedback": "Good performance on technical questions"
  }
}
```

**Status Codes:**
- `200 OK` - Attempt submitted and graded successfully
- `400 Bad Request` - Invalid input or attempt already submitted
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to submit this attempt
- `404 Not Found` - Assessment or attempt not found
- `500 Internal Server Error` - Server error

---

## 5. Interviews

### 5.1 View Scheduled Interviews

**Endpoint:** `GET /interviews/applications/{applicationId}`

**Description:** Get all interviews scheduled for a specific application

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `applicationId` (UUID) - Job application ID

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "jobApplicationId": "uuid",
      "roundNumber": 1,
      "type": "VIDEO",
      "scheduledAt": "2024-01-15T10:00:00Z",
      "durationMinutes": 60,
      "joinUrl": "https://meet.example.com/interview-123",
      "meetingId": "interview-123",
      "status": "SCHEDULED",
      "notes": "Technical interview",
      "createdAt": "2024-01-10T00:00:00Z"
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

### 5.2 View Interview Details

**Endpoint:** `GET /interviews/{interviewId}`

**Description:** Get detailed information about a specific interview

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
    "notes": "Technical interview focusing on Java and Spring Boot",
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

## 6. Notifications

### 6.1 Get Notifications

**Endpoint:** `GET /notifications`

**Description:** Get all notifications for the current user

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Query Parameters:**
- `unreadOnly` (Boolean, optional) - Filter to show only unread notifications
- `type` (String, optional) - Filter by type: `APPLICATION_STATUS`, `INTERVIEW_SCHEDULED`, `ASSESSMENT_ASSIGNED`, `MESSAGE`, `SYSTEM`, `BILLING`
- `page` (Integer, default: 0) - Page number
- `size` (Integer, default: 20) - Page size

**Example Request:**
```
GET /notifications?unreadOnly=true&page=0&size=10
```

**Response:**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid",
        "accountId": "uuid",
        "type": "APPLICATION_STATUS",
        "title": "Application Status Updated",
        "message": "Your application for Senior Software Engineer has moved to SCREENING",
        "data": {
          "applicationId": "uuid",
          "jobId": "uuid",
          "status": "SCREENING"
        },
        "read": false,
        "readAt": null,
        "sentVia": ["IN_APP", "EMAIL"],
        "createdAt": "2024-01-02T00:00:00Z"
      }
    ],
    "totalElements": 15,
    "totalPages": 2,
    "size": 10,
    "number": 0
  }
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Invalid or missing token
- `500 Internal Server Error` - Server error

---

### 6.2 Mark Notification as Read

**Endpoint:** `PATCH /notifications/{id}/read`

**Description:** Mark a notification as read

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameters:**
- `id` (UUID) - Notification ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "read": true,
    "readAt": "2024-01-02T10:00:00Z"
  }
}
```

**Status Codes:**
- `200 OK` - Notification marked as read
- `401 Unauthorized` - Invalid or missing token
- `403 Forbidden` - Not authorized to mark this notification
- `404 Not Found` - Notification not found
- `500 Internal Server Error` - Server error

---

## Complete Workflow Example

### End-to-End Candidate Journey

1. **Register Account**
   ```
   POST /auth/register
   → Receive accessToken
   ```

2. **Login**
   ```
   POST /auth/login
   → Receive accessToken
   ```

3. **Create Profile**
   ```
   POST /candidates
   → Profile created with ID
   ```

4. **Upload Resume**
   ```
   POST /candidates/{id}/resume
   → Resume parsed and stored
   ```

5. **Search Jobs**
   ```
   GET /jobs?query=engineer&location=San Francisco
   → List of matching jobs
   ```

6. **View Job Details**
   ```
   GET /jobs/{jobId}
   → Full job details
   ```

7. **Apply to Job**
   ```
   POST /applications/jobs/{jobId}/apply
   → Application submitted
   ```

8. **View My Applications**
   ```
   GET /applications/my
   → List of all applications
   ```

9. **Start Assessment** (when assigned)
   ```
   POST /assessments/{assessmentId}/attempts/start?jobApplicationId={appId}
   → Assessment attempt started
   ```

10. **Submit Assessment**
    ```
    POST /assessments/{assessmentId}/attempts/{attemptId}/submit
    → Assessment graded
    ```

11. **View Interview** (when scheduled)
    ```
    GET /interviews/applications/{applicationId}
    → Interview details
    ```

12. **Get Notifications**
    ```
    GET /notifications?unreadOnly=true
    → List of unread notifications
    ```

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

All endpoints except public job search require authentication via JWT token in the `Authorization` header:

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
- File uploads support PDF, DOC, and DOCX formats

---

**Last Updated:** 2024-11-23  
**Tested On:** xpurt_db_dev (clean database)  
**All APIs Verified:** ✅

