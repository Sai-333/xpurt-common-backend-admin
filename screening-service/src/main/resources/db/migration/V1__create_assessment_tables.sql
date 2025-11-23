-- Assessment table
CREATE TABLE assessment (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    org_id UUID NOT NULL REFERENCES organization(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(50) NOT NULL CHECK (type IN ('CODING', 'MCQ', 'ESSAY', 'PRACTICAL', 'BEHAVIORAL')),
    duration_minutes INTEGER,
    passing_score DECIMAL(5,2),
    questions JSONB,
    auto_grade BOOLEAN NOT NULL DEFAULT false,
    created_by UUID NOT NULL REFERENCES account(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_assessment_org_id ON assessment(org_id);
CREATE INDEX idx_assessment_type ON assessment(type);
CREATE INDEX idx_assessment_created_by ON assessment(created_by);

-- Assessment attempt table
CREATE TABLE assessment_attempt (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assessment_id UUID NOT NULL REFERENCES assessment(id) ON DELETE CASCADE,
    job_application_id UUID NOT NULL REFERENCES job_application(id) ON DELETE CASCADE,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP,
    score DECIMAL(5,2),
    max_score DECIMAL(5,2),
    status VARCHAR(50) NOT NULL DEFAULT 'IN_PROGRESS' CHECK (status IN ('IN_PROGRESS', 'SUBMITTED', 'GRADED', 'PASSED', 'FAILED', 'EXPIRED')),
    answers JSONB,
    graded_by UUID REFERENCES account(id),
    graded_at TIMESTAMP,
    feedback TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_assessment_attempt_assessment_id ON assessment_attempt(assessment_id);
CREATE INDEX idx_assessment_attempt_application_id ON assessment_attempt(job_application_id);
CREATE INDEX idx_assessment_attempt_status ON assessment_attempt(status);

-- Assessment assignment (links assessment to job application)
CREATE TABLE assessment_assignment (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assessment_id UUID NOT NULL REFERENCES assessment(id) ON DELETE CASCADE,
    job_application_id UUID NOT NULL REFERENCES job_application(id) ON DELETE CASCADE,
    required BOOLEAN NOT NULL DEFAULT true,
    assigned_by UUID NOT NULL REFERENCES account(id),
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deadline TIMESTAMP,
    UNIQUE(assessment_id, job_application_id)
);

CREATE INDEX idx_assessment_assignment_assessment_id ON assessment_assignment(assessment_id);
CREATE INDEX idx_assessment_assignment_application_id ON assessment_assignment(job_application_id);

