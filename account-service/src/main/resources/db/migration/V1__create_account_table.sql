-- Account table
CREATE TABLE account (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    password_hash VARCHAR(255),
    type VARCHAR(50) NOT NULL CHECK (type IN ('CANDIDATE', 'EMPLOYER', 'ADMIN')),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_account_email ON account(email);
CREATE INDEX idx_account_type ON account(type);
CREATE INDEX idx_account_active ON account(active);

-- Candidate profile table
CREATE TABLE candidate_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL UNIQUE REFERENCES account(id) ON DELETE CASCADE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    resume_url TEXT,
    resume_parsed JSONB,
    bio TEXT,
    location VARCHAR(255),
    preferred_locations TEXT[],
    remote_preference VARCHAR(50) CHECK (remote_preference IN ('REMOTE_ONLY', 'HYBRID', 'ONSITE_ONLY', 'FLEXIBLE')),
    salary_min INTEGER,
    salary_max INTEGER,
    currency VARCHAR(10) DEFAULT 'USD',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_candidate_profile_account_id ON candidate_profile(account_id);
CREATE INDEX idx_candidate_profile_location ON candidate_profile(location);

-- Skill table
CREATE TABLE skill (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_skill_name ON skill(name);
CREATE INDEX idx_skill_category ON skill(category);

-- Candidate skill junction table
CREATE TABLE candidate_skill (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_profile_id UUID NOT NULL REFERENCES candidate_profile(id) ON DELETE CASCADE,
    skill_id UUID NOT NULL REFERENCES skill(id) ON DELETE CASCADE,
    proficiency_level VARCHAR(50) CHECK (proficiency_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    years_of_experience INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(candidate_profile_id, skill_id)
);

CREATE INDEX idx_candidate_skill_profile_id ON candidate_skill(candidate_profile_id);
CREATE INDEX idx_candidate_skill_skill_id ON candidate_skill(skill_id);

