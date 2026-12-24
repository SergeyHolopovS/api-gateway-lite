CREATE TABLE services (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    base_url TEXT NOT NULL,
    description TEXT,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT services_name_nonblank CHECK (length(btrim(name)) > 0),
    CONSTRAINT services_base_url_nonblank CHECK (length(btrim(base_url)) > 0)
);
