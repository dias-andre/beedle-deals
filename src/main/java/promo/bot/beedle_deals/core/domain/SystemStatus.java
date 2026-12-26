package promo.bot.beedle_deals.core.domain;

/** Current configuration, without any secret. */
public record SystemStatus(BotStatus discord, LLMStatus ai, String mode) {
}
