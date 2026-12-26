package promo.bot.beedle_deals;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import promo.bot.beedle_deals.adapters.in.web.ApiAccessRulesTest;
import promo.bot.beedle_deals.adapters.in.web.AuthControllerTest;
import promo.bot.beedle_deals.adapters.in.web.GroupControllerTest;
import promo.bot.beedle_deals.adapters.in.web.NotificationControllerTest;
import promo.bot.beedle_deals.adapters.in.web.UserControllerTest;
import promo.bot.beedle_deals.adapters.out.db.AdminUserRepositoryAdapterTest;
import promo.bot.beedle_deals.adapters.out.DiscordNotificationServiceTest;
import promo.bot.beedle_deals.adapters.out.db.GroupRepositoryAdapterTest;
import promo.bot.beedle_deals.adapters.out.db.NotificationRepositoryAdapterTest;
import promo.bot.beedle_deals.application.AdminAuthApplicationTest;
import promo.bot.beedle_deals.application.DealApplicationTest;
import promo.bot.beedle_deals.application.GroupApplicationTest;

@Suite
@SelectClasses({
    DealApplicationTest.class,
    GroupApplicationTest.class,
    NotificationControllerTest.class,
    AuthControllerTest.class,
    UserControllerTest.class,
    GroupControllerTest.class,
    DiscordNotificationServiceTest.class,
    NotificationRepositoryAdapterTest.class,
    ApiAccessRulesTest.class,
    AdminAuthApplicationTest.class,
    AdminUserRepositoryAdapterTest.class,
    GroupRepositoryAdapterTest.class
})
class BeedleDealsApplicationTests {
  // RunsAllTests
}
