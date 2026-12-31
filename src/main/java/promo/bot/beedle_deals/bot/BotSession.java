package promo.bot.beedle_deals.bot;

import promo.bot.beedle_deals.exception.NotificationDeliveryException;
import promo.bot.beedle_deals.model.BotStatus;
import promo.bot.beedle_deals.model.Deal;


/** One bot logged in to its platform. */
public interface BotSession {
  /** Returns only after the platform accepted the message. */
  void send(Deal deal, String channelExternalId) throws NotificationDeliveryException;

  BotStatus status();

  void close();
}
