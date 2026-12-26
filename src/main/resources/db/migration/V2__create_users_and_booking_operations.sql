CREATE TABLE users (
    id              UUID PRIMARY KEY,
    telegram_id     BIGINT NOT NULL,
    crm_customer_id VARCHAR(255),
    phone           VARCHAR(64),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_users_telegram_id UNIQUE (telegram_id)
);

CREATE TABLE booking_operations (
    id                  UUID PRIMARY KEY,
    telegram_id         BIGINT NOT NULL,
    idempotency_key     VARCHAR(255) NOT NULL,
    provider_booking_id VARCHAR(255),
    status              VARCHAR(32) NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_booking_operations_idempotency_key UNIQUE (idempotency_key)
);
