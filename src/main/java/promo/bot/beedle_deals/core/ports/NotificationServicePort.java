package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;

import java.util.UUID;

public interface NotificationServicePort {
  void send(UUID botId, Deal deal, String channelExternalId) throws NotificationDeliveryException;
}
