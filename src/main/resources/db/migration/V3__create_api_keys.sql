CREATE TABLE api_keys (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    key_hash TEXT NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT api_keys_name_nonblank CHECK (length(btrim(name)) > 0),
    CONSTRAINT api_keys_hash_nonblank CHECK (length(btrim(key_hash)) > 0)
);
