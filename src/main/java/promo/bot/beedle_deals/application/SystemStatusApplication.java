package promo.bot.beedle_deals.application;

import promo.bot.beedle_deals.core.domain.LLMStatus;
import promo.bot.beedle_deals.core.domain.SystemStatus;
import promo.bot.beedle_deals.core.usecases.BotUseCases;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;
import promo.bot.beedle_deals.core.usecases.SystemStatusUseCase;

public class SystemStatusApplication implements SystemStatusUseCase {
  private final BotUseCases bots;
  private final IntegrationUseCases integrations;
  private final String mode;

  public SystemStatusApplication(BotUseCases bots, IntegrationUseCases integrations, String mode) {
    this.bots = bots;
    this.integrations = integrations;
    this.mode = mode;
  }

  @Override
  public SystemStatus get() {
    var ai = integrations.get(integrations.activeAi());
    return new SystemStatus(bots.status(), new LLMStatus(ai.configured(), ai.model()), mode);
  }
}
