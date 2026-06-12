CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(255),
    email         VARCHAR(255),
    password_hash VARCHAR(255),
    enabled       BOOLEAN
);
