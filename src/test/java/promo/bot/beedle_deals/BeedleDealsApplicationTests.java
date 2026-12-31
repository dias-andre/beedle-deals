package promo.bot.beedle_deals;

import promo.bot.beedle_deals.ai.GroqLLMGeneratorTest;
import promo.bot.beedle_deals.bot.discord.DiscordBotSessionTest;
import promo.bot.beedle_deals.bot.telegram.TelegramPlatformTest;
import promo.bot.beedle_deals.config.WebConfigTest;
import promo.bot.beedle_deals.controller.ApiAccessRulesTest;
import promo.bot.beedle_deals.controller.ApiKeyControllerTest;
import promo.bot.beedle_deals.controller.AuthControllerTest;
import promo.bot.beedle_deals.controller.GroupControllerTest;
import promo.bot.beedle_deals.controller.IntegrationControllerTest;
import promo.bot.beedle_deals.controller.NotificationControllerTest;
import promo.bot.beedle_deals.controller.UserControllerTest;
import promo.bot.beedle_deals.repository.AdminUserRepositoryTest;
import promo.bot.beedle_deals.repository.DeliveryRepositoryTest;
import promo.bot.beedle_deals.repository.GroupRepositoryTest;
import promo.bot.beedle_deals.security.SecretCipherTest;
import promo.bot.beedle_deals.service.AdminAuthServiceTest;
import promo.bot.beedle_deals.service.ApiKeyServiceTest;
import promo.bot.beedle_deals.service.BotServiceTest;
import promo.bot.beedle_deals.service.DealServiceTest;
import promo.bot.beedle_deals.service.GroupServiceTest;
import promo.bot.beedle_deals.service.IntegrationServiceTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
    DealServiceTest.class,
    GroupServiceTest.class,
    NotificationControllerTest.class,
    AuthControllerTest.class,
    UserControllerTest.class,
    GroupControllerTest.class,
    WebConfigTest.class,
    ApplicationContextTest.class,
    SecretCipherTest.class,
    DiscordBotSessionTest.class,
    BotServiceTest.class,
    TelegramPlatformTest.class,
    GroqLLMGeneratorTest.class,
    IntegrationServiceTest.class,
    IntegrationControllerTest.class,
    DeliveryRepositoryTest.class,
    ApiAccessRulesTest.class,
    AdminAuthServiceTest.class,
    ApiKeyServiceTest.class,
    ApiKeyControllerTest.class,
    AdminUserRepositoryTest.class,
    GroupRepositoryTest.class
})
class BeedleDealsApplicationTests {
  // RunsAllTests
}
