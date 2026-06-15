CREATE TABLE ingredient (
    id        BIGSERIAL PRIMARY KEY,
    name      VARCHAR(255),
    type      VARCHAR(255),
    cost      DECIMAL(10,2),
    calories  INT
);
