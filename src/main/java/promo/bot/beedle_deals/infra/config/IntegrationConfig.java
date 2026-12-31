package promo.bot.beedle_deals.infra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import promo.bot.beedle_deals.application.IntegrationApplication;
import promo.bot.beedle_deals.application.LLMRouter;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.ports.IntegrationPort;
import promo.bot.beedle_deals.core.ports.IntegrationRepositoryPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.SecretCipherPort;
import promo.bot.beedle_deals.core.usecases.BotUseCases;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Wires the integrations. Their tokens are read only after the application is up, so a bad one cannot stop it. */
@Configuration
@EnableScheduling
public class IntegrationConfig {
  private static final String DEFAULT_ANTHROPIC_MODEL = "claude-opus-5-5";

  private static final String DEFAULT_GROQ_MODEL = "openai/gpt-oss-120b";

  @Bean
  public IntegrationApplication integrationApplication(IntegrationRepositoryPort repository, SecretCipherPort cipher,
      List<IntegrationPort> adapters,
      @Value("${ANTHROPIC_API_KEY:}") String anthropicKey, @Value("${ANTHROPIC_MODEL:}") String anthropicModel,
      @Value("${GROQ_API_KEY:}") String groqKey, @Value("${GROQ_MODEL:}") String groqModel) {
    return new IntegrationApplication(repository, cipher, adapters, Map.of(
        IntegrationProvider.ANTHROPIC, new IntegrationSettings(anthropicKey,
            anthropicModel.isBlank() ? DEFAULT_ANTHROPIC_MODEL : anthropicModel),
        IntegrationProvider.GROQ, new IntegrationSettings(groqKey,
            groqModel.isBlank() ? DEFAULT_GROQ_MODEL : groqModel)));
  }

  @Bean
  @Primary
  public LLMRouter llmRouter(IntegrationUseCases integrations, List<LLMGeneratorPort> generators) {
    return new LLMRouter(integrations, generators);
  }

  @Component
  @Order(0)
  static class Connector implements ApplicationRunner {
    private final IntegrationUseCases integrations;
    private final BotUseCases bots;

    Connector(IntegrationUseCases integrations, BotUseCases bots) {
      this.integrations = integrations;
      this.bots = bots;
    }

    @Override
    public void run(ApplicationArguments arguments) {
      integrations.connectAll();
      bots.connectAll();
    }

    @Scheduled(initialDelay = 1, fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    void retry() {
      integrations.retryUnavailable();
      bots.retryUnavailable();
    }
  }
}
