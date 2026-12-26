package promo.bot.beedle_deals.core.domain;

/** {@code name} is null until the bot logs in. */
public record BotStatus(boolean configured, boolean connected, String name, int servers) {
}
