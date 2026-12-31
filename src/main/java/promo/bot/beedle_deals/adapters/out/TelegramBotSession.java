package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.ports.BotSession;

/** One Telegram bot. Experimental, like {@link TelegramPlatform}. */
@Slf4j
public class TelegramBotSession implements BotSession {
  // The limit of Telegram for the text under a photo.
  private static final int MAX_CAPTION = 1024;

  private final TelegramClient client;
  private final String username;
  private final AutoCloseable polling;

  TelegramBotSession(TelegramClient client, String username, AutoCloseable polling) {
    this.client = client;
    this.username = username;
    this.polling = polling;
  }

  @Override
  public void send(Deal deal, String channelExternalId) {
    var photo = SendPhoto.builder()
        .chatId(channelExternalId)
        .photo(new InputFile(deal.getImageUrl()))
        .caption(caption(deal))
        .build();
    try {
      client.execute(photo);
    } catch (TelegramApiException e) {
      log.warn("Telegram did not accept the message for chat {}: {}", channelExternalId, e.getClass().getSimpleName());
      throw new NotificationDeliveryException("Telegram did not accept the message for chat %s"
          .formatted(channelExternalId));
    }
  }

  // The link is never cut, the description is.
  private static String caption(Deal deal) {
    var product = deal.getProduct();
    String head = product.getGeneratedTitle() + "\n\n";
    String tail = "\n\n" + deal.getAffiliateUrl();
    String description = product.getGeneratedDescription() == null ? "" : product.getGeneratedDescription();
    int room = Math.max(0, MAX_CAPTION - head.length() - tail.length());
    return head + description.substring(0, Math.min(room, description.length())) + tail;
  }

  @Override
  public BotStatus status() {
    return new BotStatus(true, username, 0);
  }

  @Override
  public void close() {
    try {
      polling.close();
    } catch (Exception e) {
      log.warn("Could not stop a Telegram bot: {}", e.getClass().getSimpleName());
    }
  }
}
