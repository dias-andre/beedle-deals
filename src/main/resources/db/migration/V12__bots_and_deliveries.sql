-- Several bots, each with its own channels, and deals that can be delivered to several of them.
CREATE TABLE bot (
    id UUID PRIMARY KEY,
    platform VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    -- AES-GCM, as in "integration". NULL only in the sample data.
    encrypted_token TEXT,
    last_four VARCHAR(4),
    created_at TIMESTAMPTZ NOT NULL
);

-- The token cannot be moved here, because it was encrypted for the old row, and the channels
-- belong to no known bot. Both have to be registered again.
DELETE FROM integration WHERE provider = 'DISCORD';
DELETE FROM chats;

ALTER TABLE chats ADD COLUMN bot_id UUID NOT NULL REFERENCES bot(id) ON DELETE CASCADE;
ALTER TABLE chats DROP CONSTRAINT chats_external_id_key;
ALTER TABLE chats ADD CONSTRAINT unique_bot_channel UNIQUE (bot_id, external_id);

CREATE TABLE deal (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id),
    store VARCHAR(255) NOT NULL,
    external_id TEXT NOT NULL,
    affiliate_url TEXT NOT NULL,
    image_url TEXT NOT NULL,
    price_in_cents INT NOT NULL,
    discount_percent INT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT unique_store_deal UNIQUE (store, external_id, price_in_cents)
);

-- No foreign key to the bot nor to the channel: the history must survive their removal.
CREATE TABLE delivery (
    id UUID PRIMARY KEY,
    deal_id UUID NOT NULL REFERENCES deal(id),
    bot_id UUID,
    bot_name VARCHAR(50),
    bot_platform VARCHAR(20),
    channel_external_id TEXT,
    channel_name TEXT,
    sender_type VARCHAR(20),
    sender_name VARCHAR(50),
    sent_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT unique_deal_destination UNIQUE (deal_id, bot_id, channel_external_id)
);

-- Each old notification is a deal with one delivery.
INSERT INTO deal (id, product_id, store, external_id, affiliate_url, image_url, price_in_cents, discount_percent,
    created_at)
SELECT id, product_id, platform, external_id, affiliate_url, image_url, price_in_cents, discount_percent, notified_at
FROM notifications;

INSERT INTO delivery (id, deal_id, channel_external_id, channel_name, sender_type, sender_name, sent_at)
SELECT gen_random_uuid(), id, channel_external_id, channel_name, sender_type, sender_name, notified_at
FROM notifications;

DROP TABLE notifications;
