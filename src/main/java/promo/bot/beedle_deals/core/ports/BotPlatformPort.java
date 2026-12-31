package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.util.UUID;

public interface BotPlatformPort {
  BotPlatform platform();

  /**
   * Logs a bot in. The channels it registers belong to {@code botId}.
   *
   * @throws UnprocessableEntityException    when the platform refuses the token
   * @throws IntegrationUnavailableException when the platform cannot be reached
   */
  BotSession connect(String token, UUID botId);
}
