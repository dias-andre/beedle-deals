-- The admin created before this migration keeps its password and becomes "admin".
ALTER TABLE admin_user ADD COLUMN username VARCHAR(50) NOT NULL DEFAULT 'admin';
ALTER TABLE admin_user ALTER COLUMN username DROP DEFAULT;
ALTER TABLE admin_user ADD CONSTRAINT unique_admin_username UNIQUE (username);

-- Incremented to revoke every open session of the user.
ALTER TABLE admin_user ADD COLUMN session_version INTEGER NOT NULL DEFAULT 0;

ALTER TABLE admin_user DROP COLUMN singleton;
