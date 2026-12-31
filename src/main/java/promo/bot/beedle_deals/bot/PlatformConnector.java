package promo.bot.beedle_deals.bot;


import promo.bot.beedle_deals.model.BotPlatform;
import java.util.UUID;

public interface PlatformConnector {
  BotPlatform platform();

  /**
   * Logs a bot in. The channels it registers belong to {@code botId}.
   *
   * @throws UnprocessableEntityException    when the platform refuses the token
   * @throws IntegrationUnavailableException when the platform cannot be reached
   */
  BotSession connect(String token, UUID botId);
}
