CREATE TABLE products (
    id UUID PRIMARY KEY,
    tag_slug VARCHAR(255) NOT NULL,
    canonical_slug VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    generated_title VARCHAR(255) NOT NULL,
    generated_description TEXT,
    text_generated_at TIMESTAMPTZ,
    registered_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    product_id UUID REFERENCES products(id),

    platform VARCHAR(50) NOT NULL,
    external_id TEXT NOT NULL,
    affiliate_url TEXT NOT NULL,
    image_url TEXT NOT NULL,
    price_in_cents INT NOT NULL,
    discount_percent INT NOT NULL,
    notified_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_platform_deal UNIQUE(platform, external_id, price_in_cents)
);
