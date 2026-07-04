-- =============================================================================
-- Migration V2: Documents and Metadata
-- =============================================================================

-- Document status enum type
CREATE TYPE document_status AS ENUM (
    'PENDING',      -- Uploaded, awaiting processing
    'PROCESSING',   -- Currently being processed
    'PROCESSED',    -- Successfully processed and indexed
    'FAILED',       -- Processing failed
    'DELETED'       -- Soft deleted
);

-- Documents table
CREATE TABLE documents (
    id              BIGSERIAL           PRIMARY KEY,
    uuid            UUID                NOT NULL DEFAULT uuid_generate_v4() UNIQUE,
    file_name       VARCHAR(255)        NOT NULL,
    original_name   VARCHAR(255)        NOT NULL,
    file_path       VARCHAR(1000)       NOT NULL,
    file_size       BIGINT              NOT NULL,
    file_type       VARCHAR(50)         NOT NULL,
    mime_type       VARCHAR(100)        NOT NULL,
    status          document_status     NOT NULL DEFAULT 'PENDING',
    title           VARCHAR(500),
    description     TEXT,
    department      VARCHAR(100),
    language        VARCHAR(10)         DEFAULT 'en',
    version         VARCHAR(20)         DEFAULT '1.0',
    page_count      INTEGER,
    word_count      INTEGER,
    checksum        VARCHAR(64),
    -- checksum: SHA-256 hash for duplicate detection
    error_message   TEXT,
    processed_at    TIMESTAMPTZ,
    uploaded_by     BIGINT              NOT NULL REFERENCES users(id),
    created_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100)
);

COMMENT ON TABLE documents IS 'Uploaded enterprise documents';
COMMENT ON COLUMN documents.uuid IS 'Public-facing UUID for API responses';
COMMENT ON COLUMN documents.checksum IS 'SHA-256 hash for duplicate detection';
COMMENT ON COLUMN documents.file_path IS 'Relative path in file storage system';

-- Document tags (separate table for flexible tagging)
CREATE TABLE document_tags (
    document_id     BIGINT          NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    tag             VARCHAR(100)    NOT NULL,
    PRIMARY KEY (document_id, tag)
);

-- Indexes
CREATE INDEX idx_documents_uuid ON documents(uuid);
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_documents_uploaded_by ON documents(uploaded_by);
CREATE INDEX idx_documents_department ON documents(department);
CREATE INDEX idx_documents_file_type ON documents(file_type);
CREATE INDEX idx_documents_created_at ON documents(created_at DESC);
CREATE INDEX idx_documents_checksum ON documents(checksum);

-- Full-text search index on document title and description
CREATE INDEX idx_documents_fts ON documents
    USING GIN(to_tsvector('english', COALESCE(title, '') || ' ' || COALESCE(description, '')));
