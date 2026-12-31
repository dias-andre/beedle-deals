package promo.bot.beedle_deals.core.domain;

/** State of one login. {@code name} is null until the platform tells it. */
public record BotStatus(boolean connected, String name, int servers) {
}
