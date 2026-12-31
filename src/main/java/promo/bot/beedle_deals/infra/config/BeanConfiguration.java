package promo.bot.beedle_deals.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import promo.bot.beedle_deals.application.AdminAuthApplication;
import promo.bot.beedle_deals.application.ApiKeyApplication;
import promo.bot.beedle_deals.application.DealApplication;
import promo.bot.beedle_deals.application.GroupApplication;
import promo.bot.beedle_deals.application.NotificationHistoryApplication;
import promo.bot.beedle_deals.application.SystemStatusApplication;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;
import promo.bot.beedle_deals.core.ports.ApiKeyRepositoryPort;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.ports.PasswordHasherPort;
import promo.bot.beedle_deals.core.ports.ProductRepositoryPort;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;
import promo.bot.beedle_deals.application.BotApplication;
import promo.bot.beedle_deals.application.DealPreparation;
import promo.bot.beedle_deals.application.DeliveryExecutor;
import promo.bot.beedle_deals.core.ports.BotPlatformPort;
import promo.bot.beedle_deals.core.ports.BotRepositoryPort;
import promo.bot.beedle_deals.core.ports.DealRepositoryPort;
import promo.bot.beedle_deals.core.ports.DeliveryRepositoryPort;
import promo.bot.beedle_deals.core.ports.SecretCipherPort;
import promo.bot.beedle_deals.core.usecases.BotUseCases;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.util.List;

@Configuration
public class BeanConfiguration {
  @Bean
  public DealPreparation dealPreparation(ProductRepositoryPort products, DealRepositoryPort deals,
      LLMGeneratorPort llm) {
    return new DealPreparation(products, deals, llm);
  }

  @Bean
  public DeliveryExecutor deliveryExecutor(DealRepositoryPort deals, DeliveryRepositoryPort deliveries,
      NotificationServicePort notifications) {
    return new DeliveryExecutor(deals, deliveries, notifications);
  }

  @Bean
  public DealApplication postDealUseCase(GroupUseCases channels, DealPreparation preparation,
      DeliveryExecutor executor) {
    return new DealApplication(channels, preparation, executor);
  }

  @Bean
  public BotApplication botApplication(BotRepositoryPort repository, GroupRepositoryPort channels,
      SecretCipherPort cipher, List<BotPlatformPort> platforms) {
    return new BotApplication(repository, channels, cipher, platforms);
  }

  @Bean
  public NotificationHistoryApplication notificationHistoryApplication(DeliveryRepositoryPort repository) {
    return new NotificationHistoryApplication(repository);
  }

  @Bean
  public SystemStatusApplication systemStatusApplication(BotUseCases bots, IntegrationUseCases integrations, Environment environment) {
    String mode = environment.acceptsProfiles(Profiles.of("prod")) ? "prod" : "dev";
    return new SystemStatusApplication(bots, integrations, mode);
  }

  @Bean
  public GroupApplication groupApplication(GroupRepositoryPort groupRepositoryPort, BotRepositoryPort bots) {
    return new GroupApplication(groupRepositoryPort, bots);
  }

  @Bean
  public AdminAuthApplication adminAuthApplication(AdminUserRepositoryPort repository, PasswordHasherPort hasher) {
    return new AdminAuthApplication(repository, hasher);
  }

  @Bean
  public ApiKeyApplication apiKeyApplication(ApiKeyRepositoryPort repository) {
    return new ApiKeyApplication(repository);
  }
}
