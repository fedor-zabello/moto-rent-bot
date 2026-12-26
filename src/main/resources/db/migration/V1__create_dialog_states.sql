CREATE TABLE dialog_states (
    telegram_id BIGINT PRIMARY KEY,
    state       VARCHAR(64) NOT NULL,
    context     JSONB,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL
);
