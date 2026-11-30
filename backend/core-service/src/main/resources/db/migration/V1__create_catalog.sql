CREATE TABLE categories (
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMP     NOT NULL,
    updated_at  TIMESTAMP     NOT NULL,
    name        VARCHAR(100)  NOT NULL,
    description VARCHAR(2000),
    photo_key   VARCHAR(500)
);

CREATE UNIQUE INDEX categories_name_unique ON categories (lower(name));

CREATE TABLE offerings (
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMP      NOT NULL,
    updated_at  TIMESTAMP      NOT NULL,
    category_id UUID           NOT NULL REFERENCES categories (id),
    name        VARCHAR(150)   NOT NULL,
    description VARCHAR(4000),
    price       NUMERIC(12, 2) NOT NULL CHECK (price >= 0)
);

CREATE INDEX offerings_category_id_index ON offerings (category_id);

CREATE TABLE offering_photos (
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    offering_id UUID         NOT NULL REFERENCES offerings (id) ON DELETE CASCADE,
    storage_key VARCHAR(500) NOT NULL
);

CREATE INDEX offering_photos_offering_id_index ON offering_photos (offering_id);
