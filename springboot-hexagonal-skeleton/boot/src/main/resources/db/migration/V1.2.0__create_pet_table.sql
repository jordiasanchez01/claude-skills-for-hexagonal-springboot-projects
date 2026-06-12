CREATE TABLE pet (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(255),
    species    VARCHAR(255),
    birth_year INT,
    owner      VARCHAR(255)
);
