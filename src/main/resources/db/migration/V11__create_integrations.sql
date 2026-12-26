-- Services the bot depends on, configured in the panel. One row per provider.
CREATE TABLE integration (
    provider VARCHAR(30) PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    -- AES-GCM, with a key kept outside the database. NULL when only the model was changed
    -- and the token still comes from the environment.
    encrypted_token TEXT,
    last_four VARCHAR(4),
    model VARCHAR(100),
    active BOOLEAN NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

-- At most one provider of each type in use.
CREATE UNIQUE INDEX unique_active_integration ON integration (type) WHERE active;
