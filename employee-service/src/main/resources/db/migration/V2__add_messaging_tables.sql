CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    destination VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    type VARCHAR(255) NOT NULL,
    correlation_id VARCHAR(36),
    created_at TIMESTAMP NOT NULL,
    published_at TIMESTAMP
);

CREATE INDEX idx_outbox_events_unpublished ON outbox_events (published_at, created_at) WHERE published_at IS NULL;
