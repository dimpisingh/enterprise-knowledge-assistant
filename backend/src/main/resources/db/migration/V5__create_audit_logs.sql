-- =============================================================================
-- Migration V5: Audit Logs
-- Why audit logs in DB (not just log files):
--   - Queryable: "Show all actions by user X in the last 30 days"
--   - Tamper-evident: Application logs can be deleted
--   - Compliance: SOC2, GDPR, HIPAA requirements
--   - Analytics: User behavior analysis
-- =============================================================================

-- Audit event type enum
CREATE TYPE audit_event_type AS ENUM (
    'USER_LOGIN',
    'USER_LOGOUT',
    'USER_LOGIN_FAILED',
    'USER_REGISTERED',
    'USER_PASSWORD_CHANGED',
    'DOCUMENT_UPLOADED',
    'DOCUMENT_DELETED',
    'DOCUMENT_VIEWED',
    'DOCUMENT_DOWNLOADED',
    'CHAT_STARTED',
    'CHAT_MESSAGE_SENT',
    'SEARCH_PERFORMED',
    'ADMIN_ACTION',
    'RATE_LIMIT_EXCEEDED',
    'UNAUTHORIZED_ACCESS'
);

-- Audit logs table
CREATE TABLE audit_logs (
    id              BIGSERIAL           PRIMARY KEY,
    event_type      audit_event_type    NOT NULL,
    user_id         BIGINT              REFERENCES users(id) ON DELETE SET NULL,
    username        VARCHAR(100),
    -- username: Denormalized for historical accuracy (user may be deleted)
    ip_address      VARCHAR(45),
    -- VARCHAR(45): Supports both IPv4 (15 chars) and IPv6 (45 chars)
    user_agent      VARCHAR(500),
    resource_type   VARCHAR(100),
    resource_id     VARCHAR(100),
    action          VARCHAR(255)        NOT NULL,
    details         JSONB,
    -- details: Flexible event-specific data
    status          VARCHAR(20)         NOT NULL DEFAULT 'SUCCESS',
    error_message   TEXT,
    duration_ms     INTEGER,
    created_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE audit_logs IS 'Immutable audit trail for compliance and security monitoring';
COMMENT ON COLUMN audit_logs.username IS 'Denormalized username for historical accuracy';
COMMENT ON COLUMN audit_logs.details IS 'Event-specific details in JSON format';

-- Indexes optimized for common audit queries
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_event_type ON audit_logs(event_type);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);
CREATE INDEX idx_audit_logs_ip_address ON audit_logs(ip_address);
CREATE INDEX idx_audit_logs_resource ON audit_logs(resource_type, resource_id);

-- Composite index for user activity queries
CREATE INDEX idx_audit_logs_user_activity ON audit_logs(user_id, created_at DESC);

-- Partition hint comment (for future partitioning by month)
-- ALTER TABLE audit_logs PARTITION BY RANGE (created_at);
