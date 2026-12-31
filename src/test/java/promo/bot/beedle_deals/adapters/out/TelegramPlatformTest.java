package promo.bot.beedle_deals.adapters.out;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.GetMe;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Only against fake answers: nothing here proves that the real Telegram behaves like this. */
@ExtendWith(MockitoExtension.class)
public class TelegramPlatformTest {
  private final UUID botId = UUID.randomUUID();

  @Mock
  private GroupUseCases channels;

  @Mock
  private TelegramClient client;

  private LongPollingSingleThreadUpdateConsumer listener;

  private TelegramPlatform platform() {
    return new TelegramPlatform(channels, token -> client, (token, consumer) -> {
      listener = consumer;
      return () -> {
      };
    });
  }

  private void accepted() throws TelegramApiException {
    User me = mock(User.class);
    when(me.getUserName()).thenReturn("beedle_bot");
    when(client.execute(any(GetMe.class))).thenReturn(me);
  }

  private static Deal deal() {
    var product = new ProductModel();
    product.setGeneratedTitle("title");
    product.setGeneratedDescription("d".repeat(2000));
    var deal = new Deal(product, "store", "1", 100);
    deal.update("https://example.com/deal", "https://example.com/img.jpg", 10);
    return deal;
  }

  @Test
  void shouldRefuseABadToken() throws Exception {
    var error = mock(TelegramApiRequestException.class);
    when(error.getErrorCode()).thenReturn(401);
    when(client.execute(any(GetMe.class))).thenThrow(error);

    assertThrows(UnprocessableEntityException.class, () -> platform().connect("t", botId));
  }

  @Test
  void shouldSendThePhotoKeepingTheLink() throws Exception {
    accepted();
    var session = platform().connect("t", botId);

    session.send(deal(), "-100");

    var photo = ArgumentCaptor.forClass(SendPhoto.class);
    verify(client).execute(photo.capture());
    assertEquals("-100", photo.getValue().getChatId());
    assertEquals(1024, photo.getValue().getCaption().length());
    assertTrue(photo.getValue().getCaption().endsWith("https://example.com/deal"));
  }

  @Test
  void shouldTellWhenTheMessageIsRefused() throws Exception {
    accepted();
    when(client.execute(any(SendPhoto.class))).thenThrow(new TelegramApiException("refused"));
    var session = platform().connect("t", botId);

    assertThrows(NotificationDeliveryException.class, () -> session.send(deal(), "-100"));
  }

  @Test
  void shouldRegisterTheChatOfTheCommand() throws Exception {
    accepted();
    platform().connect("t", botId);
    var chat = mock(Chat.class);
    when(chat.getTitle()).thenReturn("deals");
    when(chat.getId()).thenReturn(-100L);
    var message = mock(Message.class);
    when(message.hasText()).thenReturn(true);
    when(message.getText()).thenReturn("/add_channel@Beedle_Bot");
    when(message.getChat()).thenReturn(chat);
    var update = mock(Update.class);
    when(update.hasChannelPost()).thenReturn(true);
    when(update.getChannelPost()).thenReturn(message);

    listener.consume(update);

    verify(channels).createGroup(botId, "deals", "-100");
    verify(client).execute(any(SendMessage.class));
  }
}
