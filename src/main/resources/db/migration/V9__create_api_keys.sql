CREATE TABLE api_key (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    -- SHA-256 of the key, in hexadecimal. The key itself is never stored.
    key_hash VARCHAR(64) NOT NULL,
    -- First characters of the key, so that people can tell their keys apart.
    prefix VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    last_used_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    CONSTRAINT unique_api_key_hash UNIQUE (key_hash)
);
