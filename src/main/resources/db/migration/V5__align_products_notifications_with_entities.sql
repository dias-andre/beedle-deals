-- Align the products/notifications schema (V4) with ProductModel / NotificationModel.

-- canonical_slug: entity allows 255 characters.
ALTER TABLE products ALTER COLUMN canonical_slug SET DATA TYPE VARCHAR(255);

-- text_generated_at is not mapped by any entity and was never written.
ALTER TABLE products DROP COLUMN text_generated_at;

-- Entity declares registered_at as non-nullable (the default keeps inserts working).
UPDATE products SET registered_at = CURRENT_TIMESTAMP WHERE registered_at IS NULL;
ALTER TABLE products ALTER COLUMN registered_at SET NOT NULL;

-- platform: entity allows 255 characters.
ALTER TABLE notifications ALTER COLUMN platform SET DATA TYPE VARCHAR(255);

-- Entity declares product_id and notified_at as non-nullable.
UPDATE notifications SET notified_at = CURRENT_TIMESTAMP WHERE notified_at IS NULL;
ALTER TABLE notifications ALTER COLUMN product_id SET NOT NULL;
ALTER TABLE notifications ALTER COLUMN notified_at SET NOT NULL;
