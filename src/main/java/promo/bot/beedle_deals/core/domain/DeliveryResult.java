package promo.bot.beedle_deals.core.domain;

import java.util.UUID;

/** What happened with one destination. {@code error} is null when the message was accepted. */
public record DeliveryResult(UUID channelId, String channelName, String botName, boolean sent, String error) {
}
