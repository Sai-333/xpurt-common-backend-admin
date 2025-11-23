-- Job posting table
CREATE TABLE job_posting (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    org_id UUID NOT NULL REFERENCES organization(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT,
    responsibilities TEXT,
    location VARCHAR(255),
    remote_type VARCHAR(50) CHECK (remote_type IN ('REMOTE', 'HYBRID', 'ONSITE')),
    salary_min INTEGER,
    salary_max INTEGER,
    currency VARCHAR(10) DEFAULT 'USD',
    employment_type VARCHAR(50) CHECK (employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP')),
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED', 'ARCHIVED')),
    published_at TIMESTAMP,
    closed_at TIMESTAMP,
    tags TEXT[],
    search_vector tsvector,
    created_by UUID NOT NULL REFERENCES account(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_posting_org_id ON job_posting(org_id);
CREATE INDEX idx_job_posting_status ON job_posting(status);
CREATE INDEX idx_job_posting_location ON job_posting(location);
CREATE INDEX idx_job_posting_remote_type ON job_posting(remote_type);
CREATE INDEX idx_job_posting_employment_type ON job_posting(employment_type);
CREATE INDEX idx_job_posting_created_by ON job_posting(created_by);
CREATE INDEX idx_job_posting_published_at ON job_posting(published_at);

-- Full-text search index
CREATE INDEX idx_job_posting_search ON job_posting USING GIN(search_vector);

-- Job required skill
CREATE TABLE job_required_skill (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_posting_id UUID NOT NULL REFERENCES job_posting(id) ON DELETE CASCADE,
    skill_id UUID NOT NULL REFERENCES skill(id) ON DELETE CASCADE,
    required BOOLEAN NOT NULL DEFAULT true,
    min_proficiency VARCHAR(50) CHECK (min_proficiency IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(job_posting_id, skill_id)
);

CREATE INDEX idx_job_required_skill_job_id ON job_required_skill(job_posting_id);
CREATE INDEX idx_job_required_skill_skill_id ON job_required_skill(skill_id);

-- Function to update search vector
CREATE OR REPLACE FUNCTION update_job_search_vector() RETURNS TRIGGER AS $$
BEGIN
    NEW.search_vector :=
        setweight(to_tsvector('english', COALESCE(NEW.title, '')), 'A') ||
        setweight(to_tsvector('english', COALESCE(NEW.description, '')), 'B') ||
        setweight(to_tsvector('english', COALESCE(NEW.requirements, '')), 'C') ||
        setweight(to_tsvector('english', COALESCE(NEW.location, '')), 'D');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger to auto-update search vector
CREATE TRIGGER job_posting_search_vector_update
    BEFORE INSERT OR UPDATE ON job_posting
    FOR EACH ROW EXECUTE FUNCTION update_job_search_vector();

