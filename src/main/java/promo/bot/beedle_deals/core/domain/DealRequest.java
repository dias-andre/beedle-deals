package promo.bot.beedle_deals.core.domain;

import java.util.List;
import java.util.UUID;

/** A deal to announce. {@code externalId} is the id of the product in the store, and can be null. */
public record DealRequest(String productName, String category, String store, String externalId, String affiliateUrl,
    String imageUrl, Integer priceInCents, Integer discountPercent, List<UUID> channelIds) {
}
