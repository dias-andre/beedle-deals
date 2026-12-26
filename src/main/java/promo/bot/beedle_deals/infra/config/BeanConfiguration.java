package promo.bot.beedle_deals.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import promo.bot.beedle_deals.application.AdminAuthApplication;
import promo.bot.beedle_deals.application.DealApplication;
import promo.bot.beedle_deals.application.GroupApplication;
import promo.bot.beedle_deals.application.NotificationHistoryApplication;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.NotificationRepositoryPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.ports.PasswordHasherPort;
import promo.bot.beedle_deals.core.ports.ProductRepositoryPort;

@Configuration
public class BeanConfiguration {
  @Bean
  public DealApplication postDealUseCase(NotificationServicePort notificationPort, GroupRepositoryPort groupRepo,
      ProductRepositoryPort productRepo, NotificationRepositoryPort notificationRepository, LLMGeneratorPort llm) {
    return new DealApplication(groupRepo, productRepo, notificationRepository, notificationPort, llm);
  }

  @Bean
  public NotificationHistoryApplication notificationHistoryApplication(NotificationRepositoryPort repository) {
    return new NotificationHistoryApplication(repository);
  }

  @Bean
  public GroupApplication groupApplication(GroupRepositoryPort groupRepositoryPort) {
    return new GroupApplication(groupRepositoryPort);
  }

  @Bean
  public AdminAuthApplication adminAuthApplication(AdminUserRepositoryPort repository, PasswordHasherPort hasher) {
    return new AdminAuthApplication(repository, hasher);
  }
}
