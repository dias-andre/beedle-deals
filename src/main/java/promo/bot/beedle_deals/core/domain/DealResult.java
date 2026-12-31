package promo.bot.beedle_deals.core.domain;

import java.util.List;
import java.util.UUID;

public record DealResult(UUID dealId, List<DeliveryResult> deliveries) {
}
