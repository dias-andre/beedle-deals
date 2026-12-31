package promo.bot.beedle_deals.core.domain;

/** Current configuration, without any secret. */
public record SystemStatus(BotsStatus bots, LLMStatus ai, String mode) {
}
