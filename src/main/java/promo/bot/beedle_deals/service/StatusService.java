package promo.bot.beedle_deals.service;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.model.LLMStatus;
import promo.bot.beedle_deals.model.SystemStatus;


@Service
public class StatusService {
  private final BotService bots;
  private final IntegrationService integrations;
  private final String mode;

  public StatusService(BotService bots, IntegrationService integrations, Environment environment) {
    this.bots = bots;
    this.integrations = integrations;
    this.mode = environment.acceptsProfiles(Profiles.of("prod")) ? "prod" : "dev";
  }
  public SystemStatus get() {
    var ai = integrations.get(integrations.activeAi());
    return new SystemStatus(bots.status(), new LLMStatus(ai.configured(), ai.model()), mode);
  }
}
