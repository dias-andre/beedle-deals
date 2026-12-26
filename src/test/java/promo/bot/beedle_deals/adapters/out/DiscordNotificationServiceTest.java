package promo.bot.beedle_deals.adapters.out;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.SelfUser;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DiscordNotificationServiceTest {
  @Mock
  private JDA jda;

  @Mock
  private TextChannel channel;

  @Mock
  private MessageCreateAction action;

  private final GroupModel group = new GroupModel("deals", "123", OffsetDateTime.now());
  private final NotificationModel notification = new NotificationModel();

  @BeforeEach
  void setUp() {
    var product = new ProductModel();
    product.setGeneratedTitle("title");
    product.setGeneratedDescription("description");
    notification.setProduct(product);
    notification.setAffiliateUrl("https://example.com/deal");
    notification.setImageUrl("https://example.com/img.jpg");
  }

  @Test
  void shouldWaitForDiscordConfirmation() {
    when(jda.getTextChannelById("123")).thenReturn(channel);
    when(channel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(action);
    when(action.timeout(anyLong(), any())).thenReturn(action);

    new DiscordNotificationService(jda).sendNotification(notification, group);

    verify(action).complete();
  }

  @Test
  void shouldThrowWhenDiscordRefusesTheMessage() {
    when(jda.getTextChannelById("123")).thenReturn(channel);
    when(channel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(action);
    when(action.timeout(anyLong(), any())).thenReturn(action);
    when(action.complete()).thenThrow(new IllegalStateException("refused"));

    var service = new DiscordNotificationService(jda);
    assertThrows(NotificationDeliveryException.class, () -> service.sendNotification(notification, group));
  }

  @Test
  void shouldThrowWhenChannelIsUnknown() {
    var service = new DiscordNotificationService(jda);
    assertThrows(NotificationDeliveryException.class, () -> service.sendNotification(notification, group));
  }

  @Test
  void shouldReportStatusBeforeAndAfterLogin() {
    var service = new DiscordNotificationService(jda);
    when(jda.getStatus()).thenReturn(JDA.Status.LOGGING_IN);
    assertEquals(new BotStatus(true, false, null, 0), service.status());

    var self = mock(SelfUser.class);
    when(self.getName()).thenReturn("Beedle");
    when(jda.getStatus()).thenReturn(JDA.Status.CONNECTED);
    when(jda.getSelfUser()).thenReturn(self);
    when(jda.getGuilds()).thenReturn(List.of(mock(Guild.class)));
    assertEquals(new BotStatus(true, true, "Beedle", 1), service.status());
  }
}
