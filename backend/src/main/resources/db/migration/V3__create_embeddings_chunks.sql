-- =============================================================================
-- Migration V3: Document Chunks and Vector Embeddings
--
-- Design Decision: Separate chunks from embeddings
-- - document_chunks: Stores text content and metadata
-- - The vector column is stored directly in document_chunks for simplicity
--   (Spring AI PgVectorStore uses its own table, but we maintain our own
--    for full control over metadata and citations)
-- =============================================================================

-- Document chunks table
CREATE TABLE document_chunks (
    id              BIGSERIAL       PRIMARY KEY,
    uuid            UUID            NOT NULL DEFAULT uuid_generate_v4() UNIQUE,
    document_id     BIGINT          NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    chunk_index     INTEGER         NOT NULL,
    -- chunk_index: Position of this chunk within the document (for ordering)
    content         TEXT            NOT NULL,
    content_length  INTEGER         NOT NULL,
    page_number     INTEGER,
    -- page_number: Source page for citation generation
    start_offset    INTEGER,
    end_offset      INTEGER,
    -- start/end_offset: Character positions for precise citations
    embedding       vector(1536),
    -- vector(1536): OpenAI text-embedding-3-small dimension
    -- Change to vector(768) for nomic-embed-text or bge-small
    metadata        JSONB,
    -- JSONB: Flexible metadata storage (section title, headers, etc.)
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    UNIQUE(document_id, chunk_index)
);

COMMENT ON TABLE document_chunks IS 'Text chunks from documents with vector embeddings';
COMMENT ON COLUMN document_chunks.embedding IS 'Vector embedding for semantic similarity search';
COMMENT ON COLUMN document_chunks.page_number IS 'Source page number for citation generation';
COMMENT ON COLUMN document_chunks.metadata IS 'Flexible metadata: section titles, headers, etc.';

-- HNSW Index for vector similarity search
-- Why HNSW over IVFFlat:
--   - No training required (IVFFlat needs training data)
--   - Better recall at same query time
--   - Supports incremental inserts without index rebuild
--   - Trade-off: More memory usage
CREATE INDEX idx_chunks_embedding_hnsw ON document_chunks
    USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 64);
-- m=16: Number of connections per node (higher = better recall, more memory)
-- ef_construction=64: Search width during index build (higher = better quality, slower build)

-- Standard indexes
CREATE INDEX idx_chunks_document_id ON document_chunks(document_id);
CREATE INDEX idx_chunks_page_number ON document_chunks(page_number);

-- GIN index for JSONB metadata queries
CREATE INDEX idx_chunks_metadata ON document_chunks USING GIN(metadata);

-- Full-text search on chunk content
CREATE INDEX idx_chunks_content_fts ON document_chunks
    USING GIN(to_tsvector('english', content));

-- Spring AI vector store table (managed by Spring AI)
-- We create it here so Flyway tracks it
CREATE TABLE IF NOT EXISTS vector_store (
    id          UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    content     TEXT,
    metadata    JSON,
    embedding   vector(1536)
);

CREATE INDEX IF NOT EXISTS idx_vector_store_embedding ON vector_store
    USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 64);
