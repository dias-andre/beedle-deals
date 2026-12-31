-- The titles each store used for a product, so that a known one does not need the AI.
CREATE TABLE product_title (
    id UUID PRIMARY KEY,
    store VARCHAR(255) NOT NULL,
    title_key TEXT NOT NULL,
    product_id UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT unique_store_title UNIQUE (store, title_key)
);
