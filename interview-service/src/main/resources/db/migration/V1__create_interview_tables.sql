-- Interview table
CREATE TABLE interview (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_application_id UUID NOT NULL REFERENCES job_application(id) ON DELETE CASCADE,
    round_number INTEGER NOT NULL DEFAULT 1,
    type VARCHAR(50) CHECK (type IN ('PHONE', 'VIDEO', 'ONSITE', 'TECHNICAL', 'BEHAVIORAL', 'FINAL')),
    scheduled_at TIMESTAMP NOT NULL,
    duration_minutes INTEGER DEFAULT 60,
    join_url TEXT,
    meeting_id VARCHAR(255),
    interviewer_id UUID REFERENCES account(id),
    status VARCHAR(50) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'NO_SHOW', 'RESCHEDULED')),
    notes TEXT,
    created_by UUID NOT NULL REFERENCES account(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_interview_application_id ON interview(job_application_id);
CREATE INDEX idx_interview_interviewer_id ON interview(interviewer_id);
CREATE INDEX idx_interview_status ON interview(status);
CREATE INDEX idx_interview_scheduled_at ON interview(scheduled_at);

-- Interview feedback table
CREATE TABLE feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    interview_id UUID NOT NULL REFERENCES interview(id) ON DELETE CASCADE,
    interviewer_id UUID NOT NULL REFERENCES account(id),
    overall_rating INTEGER CHECK (overall_rating >= 1 AND overall_rating <= 5),
    technical_rating INTEGER CHECK (technical_rating >= 1 AND technical_rating <= 5),
    communication_rating INTEGER CHECK (communication_rating >= 1 AND communication_rating <= 5),
    cultural_fit_rating INTEGER CHECK (cultural_fit_rating >= 1 AND cultural_fit_rating <= 5),
    strengths TEXT,
    weaknesses TEXT,
    recommendation VARCHAR(50) CHECK (recommendation IN ('STRONG_HIRE', 'HIRE', 'MAYBE', 'NO_HIRE')),
    comments TEXT,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_feedback_interview_id ON feedback(interview_id);
CREATE INDEX idx_feedback_interviewer_id ON feedback(interviewer_id);
CREATE INDEX idx_feedback_recommendation ON feedback(recommendation);

