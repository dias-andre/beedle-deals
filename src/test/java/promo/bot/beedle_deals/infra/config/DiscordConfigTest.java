package promo.bot.beedle_deals.infra.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import promo.bot.beedle_deals.adapters.in.discord.DiscordSlashCommandListener;
import promo.bot.beedle_deals.adapters.out.DisabledNotificationService;
import promo.bot.beedle_deals.adapters.out.DiscordNotificationService;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;

public class DiscordConfigTest {

  private NotificationServicePort create(String token, String profile) {
    var environment = new MockEnvironment();
    environment.setActiveProfiles(profile);
    return new DiscordConfig().notificationService(token, mock(DiscordSlashCommandListener.class), environment);
  }

  @Test
  void shouldUseDiscordWhenTokenIsSet() {
    // Constructing the real one would connect to Discord.
    try (var ignored = mockConstruction(DiscordNotificationService.class)) {
      assertInstanceOf(DiscordNotificationService.class, create("token", "dev"));
      assertInstanceOf(DiscordNotificationService.class, create("token", "prod"));
    }
  }

  @Test
  void shouldRefuseToSendWithoutToken() {
    for (String token : new String[] { "", " " }) {
      var service = create(token, "dev");
      assertInstanceOf(DisabledNotificationService.class, service);
      assertThrows(NotificationDeliveryException.class,
          () -> service.sendNotification(new NotificationModel(), new GroupModel()));
    }
  }

  @Test
  void shouldRequireTokenInProd() {
    assertThrows(IllegalStateException.class, () -> create("", "prod"));
  }
}
