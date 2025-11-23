-- Organization table
CREATE TABLE organization (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255),
    website VARCHAR(255),
    industry VARCHAR(100),
    size VARCHAR(50) CHECK (size IN ('STARTUP', 'SMALL', 'MEDIUM', 'LARGE', 'ENTERPRISE')),
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),
    logo_url TEXT,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_organization_name ON organization(name);
CREATE INDEX idx_organization_active ON organization(active);
CREATE INDEX idx_organization_domain ON organization(domain);

-- Organization user (junction table with roles and permissions)
CREATE TABLE org_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    org_id UUID NOT NULL REFERENCES organization(id) ON DELETE CASCADE,
    account_id UUID NOT NULL REFERENCES account(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL CHECK (role IN ('OWNER', 'ADMIN', 'HR_MANAGER', 'RECRUITER', 'INTERVIEWER', 'VIEWER')),
    permissions JSONB,
    invited_by UUID REFERENCES account(id),
    invite_token VARCHAR(255) UNIQUE,
    invite_token_expires_at TIMESTAMP,
    seat_consumed BOOLEAN NOT NULL DEFAULT false,
    invited_at TIMESTAMP,
    joined_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(org_id, account_id)
);

CREATE INDEX idx_org_user_org_id ON org_user(org_id);
CREATE INDEX idx_org_user_account_id ON org_user(account_id);
CREATE INDEX idx_org_user_role ON org_user(role);
CREATE INDEX idx_org_user_invite_token ON org_user(invite_token);
CREATE INDEX idx_org_user_seat_consumed ON org_user(seat_consumed);

