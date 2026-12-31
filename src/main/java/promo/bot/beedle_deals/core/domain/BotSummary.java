package promo.bot.beedle_deals.core.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

/** A bot without its token. {@code problem} is null when the platform accepted the token. */
public record BotSummary(UUID id, BotPlatform platform, String name, String lastFour, OffsetDateTime createdAt,
    boolean connected, String username, int servers, String problem) {
}
