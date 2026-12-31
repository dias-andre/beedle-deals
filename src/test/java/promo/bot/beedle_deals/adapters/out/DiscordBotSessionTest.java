package promo.bot.beedle_deals.adapters.out;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.SelfUser;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.exceptions.InvalidTokenException;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DiscordBotSessionTest {
  @Mock
  private JDA jda;

  @Mock
  private TextChannel channel;

  @Mock
  private MessageCreateAction action;

  private static Deal deal() {
    var product = new ProductModel();
    product.setGeneratedTitle("title");
    product.setGeneratedDescription("description");
    var deal = new Deal(product, "store", "1", 100);
    deal.update("https://example.com/deal", "https://example.com/img.jpg", 10);
    return deal;
  }

  private void channelAnswers() {
    when(jda.getTextChannelById("123")).thenReturn(channel);
    when(channel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(action);
    when(action.timeout(anyLong(), any())).thenReturn(action);
  }

  @Test
  void shouldWaitForDiscordConfirmation() {
    channelAnswers();

    new DiscordBotSession(jda).send(deal(), "123");

    verify(action).complete();
  }

  @Test
  void shouldThrowWhenDiscordRefusesTheMessage() {
    channelAnswers();
    when(action.complete()).thenThrow(new IllegalStateException("refused"));

    assertThrows(NotificationDeliveryException.class, () -> new DiscordBotSession(jda).send(deal(), "123"));
  }

  @Test
  void shouldThrowWhenChannelIsUnknown() {
    assertThrows(NotificationDeliveryException.class, () -> new DiscordBotSession(jda).send(deal(), "123"));
  }

  @Test
  void shouldReportStatusBeforeAndAfterLogin() {
    var session = new DiscordBotSession(jda);
    when(jda.getStatus()).thenReturn(JDA.Status.LOGGING_IN);
    assertEquals(new BotStatus(false, null, 0), session.status());

    var self = mock(SelfUser.class);
    when(self.getName()).thenReturn("Beedle");
    when(jda.getStatus()).thenReturn(JDA.Status.CONNECTED);
    when(jda.getSelfUser()).thenReturn(self);
    when(jda.getGuilds()).thenReturn(List.of(mock(Guild.class)));
    assertEquals(new BotStatus(true, "Beedle", 1), session.status());
  }

  @Test
  void shouldTellARefusedTokenFromAServiceOutOfReach() {
    var refused = new DiscordPlatform((token, id) -> {
      throw mock(InvalidTokenException.class);
    });
    var offline = new DiscordPlatform((token, id) -> {
      throw new IllegalStateException("offline");
    });

    assertThrows(UnprocessableEntityException.class, () -> refused.connect("t", UUID.randomUUID()));
    assertThrows(IntegrationUnavailableException.class, () -> offline.connect("t", UUID.randomUUID()));
  }
}
