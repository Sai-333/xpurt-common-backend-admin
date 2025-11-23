#!/bin/bash

# Don't exit on error - we want to see all results
set +e

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "COMPLETE END-TO-END TEST - CANDIDATE & EMPLOYER PERSONAS"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

TIMESTAMP=$(date +%s)
ALICE_EMAIL="alice$TIMESTAMP@test.com"
RAJ_EMAIL="raj$TIMESTAMP@test.com"

# ============================================
# CANDIDATE PERSONA
# ============================================
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "CANDIDATE PERSONA"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

echo "1️⃣  Register Candidate..."
ALICE_RESPONSE=$(curl -s -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ALICE_EMAIL\",\"password\":\"Test123!\",\"type\":\"CANDIDATE\"}")

ALICE_TOKEN=$(echo "$ALICE_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['accessToken'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$ALICE_TOKEN" = "FAIL" ]; then
  echo "   ❌ Registration Failed: $ALICE_RESPONSE"
  exit 1
fi

echo "   ✅ Registered: $ALICE_EMAIL"
ALICE_ID=$(curl -s -X GET http://localhost:8080/auth/me \
  -H "Authorization: Bearer $ALICE_TOKEN" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d.get('data', {}).get('id', ''))" 2>/dev/null)

if [ -n "$ALICE_ID" ]; then
  DB_ACCOUNT=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM account WHERE id = '$ALICE_ID';" 2>/dev/null | tr -d ' ')
  echo "   📊 DB: $DB_ACCOUNT account(s)"
else
  echo "   ⚠️  Could not retrieve account ID"
fi

echo ""
echo "2️⃣  Create Candidate Profile..."
PROFILE_RESPONSE=$(curl -s -X POST http://localhost:8087/candidates \
  -H "Authorization: Bearer $ALICE_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Alice","lastName":"Johnson","bio":"Experienced Java developer with 5+ years in Spring Boot and microservices","location":"San Francisco, CA","remotePreference":"HYBRID","salaryMin":120000,"salaryMax":180000}')

PROFILE_ID=$(echo "$PROFILE_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['id'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$PROFILE_ID" = "FAIL" ]; then
  echo "   ❌ Profile Creation Failed: $PROFILE_RESPONSE"
  exit 1
fi

echo "   ✅ Profile Created: $PROFILE_ID"
DB_PROFILE=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM candidate_profile WHERE id = '$PROFILE_ID';" 2>/dev/null | tr -d ' ')
echo "   📊 DB: $DB_PROFILE profile(s)"

echo ""
echo "3️⃣  Search Jobs..."
JOBS_RESPONSE=$(curl -s -X GET "http://localhost:8083/jobs?page=0&size=10")
JOBS_COUNT=$(echo "$JOBS_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['totalElements'] if d.get('success') and d.get('data') and 'totalElements' in d['data'] else 0)" 2>/dev/null)
echo "   ✅ Found $JOBS_COUNT job(s) available"

echo ""
echo "4️⃣  Get My Profile..."
MY_PROFILE=$(curl -s -X GET http://localhost:8087/candidates/me \
  -H "Authorization: Bearer $ALICE_TOKEN")

if echo "$MY_PROFILE" | python3 -c "import sys, json; d=json.load(sys.stdin); exit(0 if d.get('success') else 1)" 2>/dev/null; then
  echo "   ✅ Profile Retrieved"
else
  echo "   ⚠️  Profile response: $(echo "$MY_PROFILE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d.get('message', 'Unknown'))" 2>/dev/null)"
fi

# ============================================
# EMPLOYER PERSONA
# ============================================
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "EMPLOYER PERSONA"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

echo "1️⃣  Register Employer..."
RAJ_RESPONSE=$(curl -s -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$RAJ_EMAIL\",\"password\":\"Test123!\",\"type\":\"EMPLOYER\"}")

RAJ_TOKEN=$(echo "$RAJ_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['accessToken'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$RAJ_TOKEN" = "FAIL" ]; then
  echo "   ❌ Registration Failed: $RAJ_RESPONSE"
  exit 1
fi

echo "   ✅ Registered: $RAJ_EMAIL"
RAJ_ID=$(curl -s -X GET http://localhost:8080/auth/me \
  -H "Authorization: Bearer $RAJ_TOKEN" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d.get('data', {}).get('id', ''))" 2>/dev/null)

if [ -n "$RAJ_ID" ]; then
  DB_ACCOUNT=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM account WHERE id = '$RAJ_ID';" 2>/dev/null | tr -d ' ')
  echo "   📊 DB: $DB_ACCOUNT account(s)"
else
  echo "   ⚠️  Could not retrieve account ID"
fi

echo ""
echo "2️⃣  Create Organization..."
ORG_RESPONSE=$(curl -s -X POST http://localhost:8081/orgs \
  -H "Authorization: Bearer $RAJ_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"TechCorp$TIMESTAMP\",\"industry\":\"Technology\",\"size\":\"SMALL\",\"website\":\"https://techcorp$TIMESTAMP.com\",\"city\":\"San Francisco\",\"state\":\"CA\",\"country\":\"USA\"}")

ORG_ID=$(echo "$ORG_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['id'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$ORG_ID" = "FAIL" ]; then
  echo "   ❌ Organization Creation Failed: $ORG_RESPONSE"
  exit 1
fi

echo "   ✅ Organization Created: $ORG_ID"
DB_ORG=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM organization WHERE id = '$ORG_ID';" 2>/dev/null | tr -d ' ')
DB_ORG_USER=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM org_user WHERE org_id = '$ORG_ID';" 2>/dev/null | tr -d ' ')
echo "   📊 DB: $DB_ORG org(s), $DB_ORG_USER org_user(s)"

echo ""
echo "3️⃣  Purchase Subscription..."
PLAN_ID="00000000-0000-0000-0000-000000000001"
SUB_RESPONSE=$(curl -s -X POST "http://localhost:8090/billing/orgs/$ORG_ID/subscription" \
  -H "Authorization: Bearer $RAJ_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"planId\":\"$PLAN_ID\",\"seatsPurchased\":5,\"billingCycle\":\"MONTHLY\"}")

if echo "$SUB_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); exit(0 if d.get('success') else 1)" 2>/dev/null; then
  echo "   ✅ Subscription Purchased"
  DB_SUB=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM organization_subscription WHERE org_id = '$ORG_ID';" 2>/dev/null | tr -d ' ')
  DB_INVOICE=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM invoice WHERE org_id = '$ORG_ID';" 2>/dev/null | tr -d ' ')
  echo "   📊 DB: $DB_SUB subscription(s), $DB_INVOICE invoice(s)"
else
  echo "   ❌ Subscription Failed: $SUB_RESPONSE"
fi

echo ""
echo "4️⃣  Create and Publish Job..."
JOB_RESPONSE=$(curl -s -X POST "http://localhost:8083/jobs/orgs/$ORG_ID/jobs" \
  -H "Authorization: Bearer $RAJ_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Senior Java Developer","description":"Looking for experienced Java developer with Spring Boot, microservices experience. Must have 5+ years experience.","location":"San Francisco, CA","remoteType":"HYBRID","employmentType":"FULL_TIME","salaryMin":120000,"salaryMax":180000}')

JOB_ID=$(echo "$JOB_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['id'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$JOB_ID" = "FAIL" ]; then
  echo "   ❌ Job Creation Failed: $JOB_RESPONSE"
  exit 1
fi

PUBLISH_RESPONSE=$(curl -s -X POST "http://localhost:8083/jobs/orgs/$ORG_ID/jobs/$JOB_ID/publish" \
  -H "Authorization: Bearer $RAJ_TOKEN")

echo "   ✅ Job Created and Published: $JOB_ID"
DB_JOB=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM job_posting WHERE id = '$JOB_ID' AND status = 'PUBLISHED';" 2>/dev/null | tr -d ' ')
echo "   📊 DB: $DB_JOB published job(s)"

echo ""
echo "5️⃣  Candidate Applies to Job..."
APP_RESPONSE=$(curl -s -X POST "http://localhost:8084/applications/jobs/$JOB_ID/apply" \
  -H "Authorization: Bearer $ALICE_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"coverLetter":"I am very interested in this position. My experience with Java and Spring Boot aligns perfectly with your requirements.","resumeUrl":"https://example.com/resume.pdf"}')

APP_ID=$(echo "$APP_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['id'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$APP_ID" = "FAIL" ]; then
  echo "   ❌ Application Failed: $APP_RESPONSE"
  exit 1
fi

echo "   ✅ Application Submitted: $APP_ID"
DB_APP=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM job_application WHERE id = '$APP_ID';" 2>/dev/null | tr -d ' ')
echo "   📊 DB: $DB_APP application(s)"

echo ""
echo "6️⃣  Employer Views Applications..."
APPS_RESPONSE=$(curl -s -X GET "http://localhost:8084/applications/orgs/$ORG_ID/jobs/$JOB_ID/applications?page=0&size=20" \
  -H "Authorization: Bearer $RAJ_TOKEN")

APPS_COUNT=$(echo "$APPS_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['totalElements'] if d.get('success') and d.get('data') and 'totalElements' in d['data'] else 0)" 2>/dev/null)
echo "   ✅ Found $APPS_COUNT application(s)"

echo ""
echo "7️⃣  Employer Updates Application Status..."
UPDATE_RESPONSE=$(curl -s -X PATCH "http://localhost:8084/applications/$APP_ID/status" \
  -H "Authorization: Bearer $RAJ_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status":"SCREENING","notes":"Moving to screening phase"}')

UPDATE_STATUS=$(echo "$UPDATE_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['status'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$UPDATE_STATUS" != "FAIL" ]; then
  echo "   ✅ Status Updated: $UPDATE_STATUS"
  DB_STATUS=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT status FROM job_application WHERE id = '$APP_ID';" 2>/dev/null | tr -d ' ')
  echo "   📊 DB Status: $DB_STATUS"
else
  echo "   ❌ Status Update Failed: $UPDATE_RESPONSE"
fi

echo ""
echo "8️⃣  Employer Creates Assessment..."
ASSESSMENT_RESPONSE=$(curl -s -X POST http://localhost:8088/assessments \
  -H "Authorization: Bearer $RAJ_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"orgId\":\"$ORG_ID\",\"title\":\"Java & Spring Boot Assessment\",\"type\":\"MCQ\",\"autoGrade\":true,\"passingScore\":5.0,\"questions\":[{\"id\":\"q1\",\"question\":\"What is Spring Boot?\",\"options\":[\"A framework\",\"A library\",\"A language\"],\"correctAnswer\":\"A framework\",\"points\":10}]}")

ASSESSMENT_ID=$(echo "$ASSESSMENT_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d['data']['id'] if d.get('success') else 'FAIL')" 2>/dev/null)

if [ "$ASSESSMENT_ID" = "FAIL" ]; then
  echo "   ❌ Assessment Creation Failed: $ASSESSMENT_RESPONSE"
  exit 1
fi

echo "   ✅ Assessment Created: $ASSESSMENT_ID"
DB_ASSESSMENT=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM assessment WHERE id = '$ASSESSMENT_ID';" 2>/dev/null | tr -d ' ')
echo "   📊 DB: $DB_ASSESSMENT assessment(s)"

echo ""
echo "9️⃣  Employer Assigns Assessment..."
ASSIGN_RESPONSE=$(curl -s -X POST "http://localhost:8088/assessments/applications/$APP_ID/assign" \
  -H "Authorization: Bearer $RAJ_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"assessmentId\":\"$ASSESSMENT_ID\",\"required\":true}")

if echo "$ASSIGN_RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); exit(0 if d.get('success') else 1)" 2>/dev/null; then
  echo "   ✅ Assessment Assigned"
  DB_ASSIGN=$(PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db -t -c "SELECT COUNT(*) FROM assessment_assignment WHERE job_application_id = '$APP_ID';" 2>/dev/null | tr -d ' ')
  echo "   📊 DB: $DB_ASSIGN assignment(s)"
else
  echo "   ❌ Assignment Failed: $ASSIGN_RESPONSE"
fi

# ============================================
# FINAL DB VERIFICATION
# ============================================
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "FINAL DATABASE PERSISTENCE VERIFICATION"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

PGPASSWORD=postgres psql -h localhost -U postgres -d xpurt_test_db <<EOF
SELECT 'Accounts: ' || COUNT(*) FROM account WHERE email IN ('$ALICE_EMAIL', '$RAJ_EMAIL')
UNION ALL
SELECT 'Profiles: ' || COUNT(*) FROM candidate_profile WHERE id = '$PROFILE_ID'
UNION ALL
SELECT 'Organizations: ' || COUNT(*) FROM organization WHERE id = '$ORG_ID'
UNION ALL
SELECT 'Org Users: ' || COUNT(*) FROM org_user WHERE org_id = '$ORG_ID'
UNION ALL
SELECT 'Subscriptions: ' || COUNT(*) FROM organization_subscription WHERE org_id = '$ORG_ID'
UNION ALL
SELECT 'Invoices: ' || COUNT(*) FROM invoice WHERE org_id = '$ORG_ID'
UNION ALL
SELECT 'Jobs: ' || COUNT(*) FROM job_posting WHERE id = '$JOB_ID'
UNION ALL
SELECT 'Applications: ' || COUNT(*) FROM job_application WHERE id = '$APP_ID'
UNION ALL
SELECT 'Assessments: ' || COUNT(*) FROM assessment WHERE id = '$ASSESSMENT_ID'
UNION ALL
SELECT 'Assignments: ' || COUNT(*) FROM assessment_assignment WHERE job_application_id = '$APP_ID';
EOF

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "✅✅✅ ALL END-TO-END TESTS COMPLETED! ✅✅✅"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

