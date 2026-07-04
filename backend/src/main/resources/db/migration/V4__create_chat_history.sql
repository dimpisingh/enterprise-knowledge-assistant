-- =============================================================================
-- Migration V4: Chat Sessions and Message History
-- =============================================================================

-- Chat sessions
CREATE TABLE chat_sessions (
    id              BIGSERIAL       PRIMARY KEY,
    uuid            UUID            NOT NULL DEFAULT uuid_generate_v4() UNIQUE,
    user_id         BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title           VARCHAR(500),
    -- title: Auto-generated from first question
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    message_count   INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    last_message_at TIMESTAMPTZ
);

COMMENT ON TABLE chat_sessions IS 'User chat sessions for conversation history';

-- Message roles enum
CREATE TYPE message_role AS ENUM ('USER', 'ASSISTANT', 'SYSTEM');

-- Chat messages
CREATE TABLE chat_messages (
    id              BIGSERIAL       PRIMARY KEY,
    uuid            UUID            NOT NULL DEFAULT uuid_generate_v4() UNIQUE,
    session_id      BIGINT          NOT NULL REFERENCES chat_sessions(id) ON DELETE CASCADE,
    role            message_role    NOT NULL,
    content         TEXT            NOT NULL,
    tokens_used     INTEGER,
    response_time   INTEGER,
    -- response_time: Milliseconds for performance analytics
    model_used      VARCHAR(100),
    citations       JSONB,
    -- citations: Array of {documentId, documentName, pageNumber, chunkId}
    metadata        JSONB,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE chat_messages IS 'Individual messages within chat sessions';
COMMENT ON COLUMN chat_messages.citations IS 'Source document citations for RAG responses';
COMMENT ON COLUMN chat_messages.response_time IS 'LLM response time in milliseconds';

-- Feedback table
CREATE TABLE feedback (
    id              BIGSERIAL       PRIMARY KEY,
    message_id      BIGINT          NOT NULL REFERENCES chat_messages(id) ON DELETE CASCADE,
    user_id         BIGINT          NOT NULL REFERENCES users(id),
    rating          SMALLINT        NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment         TEXT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE feedback IS 'User feedback on AI responses';

-- Indexes
CREATE INDEX idx_chat_sessions_user_id ON chat_sessions(user_id);
CREATE INDEX idx_chat_sessions_uuid ON chat_sessions(uuid);
CREATE INDEX idx_chat_sessions_created_at ON chat_sessions(created_at DESC);
CREATE INDEX idx_chat_messages_session_id ON chat_messages(session_id);
CREATE INDEX idx_chat_messages_uuid ON chat_messages(uuid);
CREATE INDEX idx_chat_messages_created_at ON chat_messages(created_at DESC);
CREATE INDEX idx_feedback_message_id ON feedback(message_id);
CREATE INDEX idx_feedback_user_id ON feedback(user_id);
