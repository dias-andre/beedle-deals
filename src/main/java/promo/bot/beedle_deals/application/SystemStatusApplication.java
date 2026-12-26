package promo.bot.beedle_deals.application;

import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.LLMStatus;
import promo.bot.beedle_deals.core.domain.SystemStatus;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;
import promo.bot.beedle_deals.core.usecases.SystemStatusUseCase;

public class SystemStatusApplication implements SystemStatusUseCase {
  private final NotificationServicePort notificationService;
  private final IntegrationUseCases integrations;
  private final String mode;

  public SystemStatusApplication(NotificationServicePort notificationService, IntegrationUseCases integrations,
      String mode) {
    this.notificationService = notificationService;
    this.integrations = integrations;
    this.mode = mode;
  }

  @Override
  public SystemStatus get() {
    var discord = integrations.get(IntegrationProvider.DISCORD);
    var ai = integrations.get(IntegrationProvider.ANTHROPIC);
    BotStatus bot = notificationService.status();
    return new SystemStatus(new BotStatus(discord.configured(), bot.connected(), bot.name(), bot.servers()),
        new LLMStatus(ai.configured(), ai.model()), mode);
  }
}
