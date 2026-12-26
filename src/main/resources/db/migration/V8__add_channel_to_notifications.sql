-- Copied from the channel, not a foreign key: the history must survive the removal of the channel.
-- NULL for the notifications sent before this migration.
ALTER TABLE notifications ADD COLUMN channel_external_id TEXT;
ALTER TABLE notifications ADD COLUMN channel_name TEXT;
