package promo.bot.beedle_deals.application;

import promo.bot.beedle_deals.core.domain.SystemStatus;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.usecases.SystemStatusUseCase;

public class SystemStatusApplication implements SystemStatusUseCase {
  private final NotificationServicePort notificationService;
  private final LLMGeneratorPort llm;
  private final String mode;

  public SystemStatusApplication(NotificationServicePort notificationService, LLMGeneratorPort llm, String mode) {
    this.notificationService = notificationService;
    this.llm = llm;
    this.mode = mode;
  }

  @Override
  public SystemStatus get() {
    return new SystemStatus(notificationService.status(), llm.status(), mode);
  }
}
