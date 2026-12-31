package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.AiModel;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationStatus;

import java.util.List;

public interface IntegrationUseCases {
  List<IntegrationStatus> list();

  IntegrationStatus get(IntegrationProvider provider);

  /**
   * Checks the settings with the service, stores them and starts to use them. What is null or blank keeps its
   * current value, so without any value it only tests the connection. Nothing changes when the service refuses.
   */
  IntegrationStatus update(IntegrationProvider provider, String token, String model);

  /** Forgets what the panel configured and goes back to the environment variables, if they are set. */
  IntegrationStatus remove(IntegrationProvider provider);

  /** Makes this AI the one that writes the posts. It must have a token. */
  IntegrationStatus activate(IntegrationProvider provider);

  /** The chosen AI. Without a choice, or when the chosen one has no token, the first that has one. */
  IntegrationProvider activeAi();

  List<AiModel> models(IntegrationProvider provider);

  /** Connects every configured service. Failures are recorded, not thrown. */
  void connectAll();

  /** Connects again the services that could not be reached. */
  void retryUnavailable();
}
