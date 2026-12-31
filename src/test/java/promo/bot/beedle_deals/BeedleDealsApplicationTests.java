package promo.bot.beedle_deals;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import promo.bot.beedle_deals.adapters.in.web.ApiAccessRulesTest;
import promo.bot.beedle_deals.adapters.in.web.ApiKeyControllerTest;
import promo.bot.beedle_deals.adapters.in.web.AuthControllerTest;
import promo.bot.beedle_deals.adapters.in.web.GroupControllerTest;
import promo.bot.beedle_deals.adapters.in.web.NotificationControllerTest;
import promo.bot.beedle_deals.adapters.in.web.UserControllerTest;
import promo.bot.beedle_deals.adapters.in.web.IntegrationControllerTest;
import promo.bot.beedle_deals.adapters.out.AesGcmSecretCipherTest;
import promo.bot.beedle_deals.adapters.out.DiscordBotSessionTest;
import promo.bot.beedle_deals.application.BotApplicationTest;
import promo.bot.beedle_deals.adapters.out.TelegramPlatformTest;
import promo.bot.beedle_deals.application.IntegrationApplicationTest;
import promo.bot.beedle_deals.adapters.out.GroqLLMGeneratorTest;
import promo.bot.beedle_deals.adapters.out.db.AdminUserRepositoryAdapterTest;
import promo.bot.beedle_deals.adapters.out.db.GroupRepositoryAdapterTest;
import promo.bot.beedle_deals.adapters.out.db.DeliveryRepositoryAdapterTest;
import promo.bot.beedle_deals.application.AdminAuthApplicationTest;
import promo.bot.beedle_deals.application.ApiKeyApplicationTest;
import promo.bot.beedle_deals.application.DealApplicationTest;
import promo.bot.beedle_deals.application.GroupApplicationTest;
import promo.bot.beedle_deals.infra.config.ApplicationContextTest;
import promo.bot.beedle_deals.infra.config.WebConfigTest;

@Suite
@SelectClasses({
    DealApplicationTest.class,
    GroupApplicationTest.class,
    NotificationControllerTest.class,
    AuthControllerTest.class,
    UserControllerTest.class,
    GroupControllerTest.class,
    WebConfigTest.class,
    ApplicationContextTest.class,
    AesGcmSecretCipherTest.class,
    DiscordBotSessionTest.class,
    BotApplicationTest.class,
    TelegramPlatformTest.class,
    GroqLLMGeneratorTest.class,
    IntegrationApplicationTest.class,
    IntegrationControllerTest.class,
    DeliveryRepositoryAdapterTest.class,
    ApiAccessRulesTest.class,
    AdminAuthApplicationTest.class,
    ApiKeyApplicationTest.class,
    ApiKeyControllerTest.class,
    AdminUserRepositoryAdapterTest.class,
    GroupRepositoryAdapterTest.class
})
class BeedleDealsApplicationTests {
  // RunsAllTests
}
