package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;

/** One bot logged in to its platform. */
public interface BotSession {
  /** Returns only after the platform accepted the message. */
  void send(Deal deal, String channelExternalId) throws NotificationDeliveryException;

  BotStatus status();

  void close();
}
