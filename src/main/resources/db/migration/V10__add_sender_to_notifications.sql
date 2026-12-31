-- Copied from the API key or user that sent the deal, so that the history survives their removal.
-- NULL for the notifications sent before this migration, or without credentials outside "prod".
ALTER TABLE notifications ADD COLUMN sender_type VARCHAR(20);
ALTER TABLE notifications ADD COLUMN sender_name VARCHAR(50);
