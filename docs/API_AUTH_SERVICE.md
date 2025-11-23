# Auth Service API Documentation

**Base URL:** `http://localhost:8080`  
**Service Port:** 8080

## Overview

The Auth Service handles user authentication, registration, token management, and account operations.

---

## Endpoints

### POST /auth/register

Register a new user account (candidate or employer).

**Authentication:** Not required

**Request Body:**
```json
{
  "email": "user@example.com",
  "phone": "+1234567890",
  "password": "SecurePass123!",
  "type": "CANDIDATE"
}
```

**Request Fields:**
- `email` (string, required): Valid email address
- `phone` (string, optional): Phone number
- `password` (string, required): Minimum 8 characters
- `type` (string, required): One of `CANDIDATE`, `EMPLOYER`, `ADMIN`

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9.eyJhY2NvdW50SWQiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAiLCJlbWFpbCI6InVzZXJAZXhhbXBsZS5jb20iLCJ0eXBlIjoiQ0FORElEQVRFIiwiZXhwIjoxNzA1MzI0MDAwfQ...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAiLCJ0eXBlIjoiUkVGUkVTSCIsImV4cCI6MTcwNzkxNjAwMH0...",
    "accountId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "type": "CANDIDATE"
  },
  "message": "Registration successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `400 Bad Request`: Validation error (invalid email, weak password)
- `400 Bad Request`: Email already registered

**Example:**
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "password": "SecurePass123!",
    "type": "CANDIDATE"
  }'
```

---

### POST /auth/login

Login with email and password.

**Authentication:** Not required

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123!"
}
```

**Request Fields:**
- `email` (string, required): Registered email address
- `password` (string, required): User password

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "accountId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "type": "CANDIDATE"
  },
  "message": "Login successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `401 Unauthorized`: Invalid credentials
- `401 Unauthorized`: Account is inactive

**Example:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "password": "SecurePass123!"
  }'
```

---

### POST /auth/refresh

Refresh access token using refresh token.

**Authentication:** Not required (refresh token in body)

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**Request Fields:**
- `refreshToken` (string, required): Valid refresh token

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "accountId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "type": "CANDIDATE"
  },
  "message": "Token refreshed",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Note:** Refresh token is rotated (new refresh token issued, old one invalidated).

**Error Responses:**
- `401 Unauthorized`: Invalid or expired refresh token
- `401 Unauthorized`: Account is inactive

**Example:**
```bash
curl -X POST http://localhost:8080/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
  }'
```

---

### GET /auth/me

Get current authenticated user's account information.

**Authentication:** Required (Bearer token)

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accountId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "phone": "+1234567890",
    "type": "CANDIDATE",
    "active": true,
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `401 Unauthorized`: Invalid or missing token
- `404 Not Found`: Account not found

**Example:**
```bash
curl -X GET http://localhost:8080/auth/me \
  -H "Authorization: Bearer <access_token>"
```

---

### PUT /auth/me

Update current authenticated user's profile.

**Authentication:** Required (Bearer token)

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "email": "newemail@example.com",
  "phone": "+9876543210"
}
```

**Request Fields:**
- `email` (string, optional): New email address (triggers verification)
- `phone` (string, optional): New phone number

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accountId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "newemail@example.com",
    "phone": "+9876543210",
    "type": "CANDIDATE",
    "active": true,
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T11:00:00Z"
  },
  "message": "Profile updated successfully",
  "timestamp": "2024-01-15T11:00:00Z"
}
```

**Error Responses:**
- `400 Bad Request`: Email already in use
- `401 Unauthorized`: Invalid or missing token
- `404 Not Found`: Account not found

**Example:**
```bash
curl -X PUT http://localhost:8080/auth/me \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "phone": "+1234567890"
  }'
```

---

## Token Information

**Access Token:**
- Expiration: 15 minutes
- Contains: `accountId`, `email`, `type`, `role` (if applicable)
- Used in: `Authorization: Bearer <token>` header

**Refresh Token:**
- Expiration: 30 days
- Used to: Obtain new access token
- Rotation: New refresh token issued on refresh

---

## Error Response Format

All error responses follow this format:

```json
{
  "success": false,
  "error": "Error message here",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Common HTTP Status Codes:**
- `200 OK`: Request successful
- `201 Created`: Resource created successfully
- `400 Bad Request`: Validation error or invalid request
- `401 Unauthorized`: Authentication required or invalid token
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Server error

---

## Testing

### Quick Test Flow

```bash
# 1. Register
REGISTER_RESPONSE=$(curl -s -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"TestPass123!","type":"CANDIDATE"}')

# 2. Extract token
TOKEN=$(echo $REGISTER_RESPONSE | jq -r '.data.accessToken')

# 3. Get profile
curl -X GET http://localhost:8080/auth/me \
  -H "Authorization: Bearer $TOKEN"

# 4. Update profile
curl -X PUT http://localhost:8080/auth/me \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"phone":"+1234567890"}'
```

---

**Last Updated:** 2024-01-15  
**Version:** 1.0.0

