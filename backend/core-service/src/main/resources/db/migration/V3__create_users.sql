CREATE TABLE users (
    id            UUID PRIMARY KEY,
    created_at    TIMESTAMP    NOT NULL,
    updated_at    TIMESTAMP    NOT NULL,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    phone         VARCHAR(30),
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('CLIENT', 'PROVIDER'))
);

CREATE UNIQUE INDEX users_email_unique ON users (lower(email));
