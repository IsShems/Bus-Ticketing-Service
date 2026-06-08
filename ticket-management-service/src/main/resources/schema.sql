DROP TABLE IF EXISTS tickets CASCADE;

CREATE TABLE tickets (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    trip_id BIGINT NOT NULL,
    payment_id UUID,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL
);