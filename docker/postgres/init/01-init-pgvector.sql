
-- =============================================================================
-- PostgreSQL Initialization Script
-- Runs ONCE when the PostgreSQL container is first created.
--
-- Why this file:
--   The pgvector extension must be created before Flyway migrations run.
--   Flyway migrations create tables that USE the vector type.
--   If the extension doesn't exist, Flyway migrations will fail.
--
-- The pgvector/pgvector Docker image has the extension installed,
-- but it still needs to be ENABLED per database.
-- =============================================================================

-- Enable pgvector extension
-- This makes the 'vector' data type and similarity operators available
CREATE EXTENSION IF NOT EXISTS vector;

-- Enable pg_trgm for trigram-based text search (used in hybrid search)
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Enable uuid-ossp for UUID generation in PostgreSQL
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Enable pg_stat_statements for query performance monitoring
CREATE EXTENSION IF NOT EXISTS pg_stat_statements;

-- Verify extensions are installed
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_extension WHERE extname = 'vector'
    ) THEN
        RAISE EXCEPTION 'pgvector extension failed to install';
    END IF;
    RAISE NOTICE 'pgvector extension successfully installed';
END
$$;
