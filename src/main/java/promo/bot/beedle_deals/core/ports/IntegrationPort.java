package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.AiModel;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.util.List;

/** An adapter that needs a token. It starts without one and can receive another while running. */
public interface IntegrationPort {
  IntegrationProvider provider();

  /**
   * Checks the settings with the service and starts to use them. When it throws, the previous ones stay in use.
   *
   * @throws UnprocessableEntityException    when the service refuses them
   * @throws IntegrationUnavailableException when the service cannot be reached
   */
  void connect(IntegrationSettings settings);

  void disconnect();

  /** Models that the current token can use. Empty for services without models. */
  default List<AiModel> models() {
    return List.of();
  }
}
