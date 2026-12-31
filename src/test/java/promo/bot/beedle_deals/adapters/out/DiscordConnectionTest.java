package promo.bot.beedle_deals.adapters.out;

import net.dv8tion.jda.api.exceptions.InvalidTokenException;
import org.junit.jupiter.api.Test;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DiscordConnectionTest {

  private final DiscordNotificationService first = mock(DiscordNotificationService.class);
  private final DiscordNotificationService second = mock(DiscordNotificationService.class);
  private final DiscordConnection connection = new DiscordConnection(token -> switch (token) {
    case "first" -> first;
    case "second" -> second;
    case "invalid" -> throw new InvalidTokenException();
    default -> throw new IllegalStateException("offline");
  });

  private void connect(String token) {
    connection.connect(new IntegrationSettings(token, null));
  }

  private void send() {
    connection.sendNotification(new NotificationModel(), new GroupModel());
  }

  @Test
  void shouldRefuseToSendUntilConnected() {
    assertThrows(NotificationDeliveryException.class, this::send);
    assertEquals(new BotStatus(false, false, null, 0), connection.status());

    connect("first");
    send();

    verify(first).sendNotification(any(), any());
  }

  @Test
  void shouldReplaceTheBot() {
    connect("first");
    connect("second");
    send();

    verify(first).close();
    verify(first, never()).sendNotification(any(), any());
    verify(second).sendNotification(any(), any());
  }

  @Test
  void shouldKeepTheBotWhenTheNewTokenFails() {
    connect("first");

    assertThrows(UnprocessableEntityException.class, () -> connect("invalid"));
    assertThrows(IntegrationUnavailableException.class, () -> connect("offline"));
    send();

    verify(first, never()).close();
    verify(first).sendNotification(any(), any());
  }

  @Test
  void shouldDisconnect() {
    connect("first");
    connection.disconnect();

    verify(first).close();
    assertThrows(NotificationDeliveryException.class, this::send);
  }
}
