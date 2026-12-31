package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;

public interface NotificationServicePort {
  void sendNotification(NotificationModel notificationData, GroupModel gp) throws NotificationDeliveryException;

  BotStatus status();
}
