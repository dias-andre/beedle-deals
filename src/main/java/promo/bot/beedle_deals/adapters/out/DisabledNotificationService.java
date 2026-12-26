package promo.bot.beedle_deals.adapters.out;

import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

/** Takes the place of the Discord adapter when there is no token, so that the rest of the application still runs. */
public class DisabledNotificationService implements NotificationServicePort {

  @Override
  public void sendNotification(NotificationModel payload, GroupModel gp) {
    throw new NotificationDeliveryException("Discord is not configured: set DISCORD_TOKEN to send deals");
  }

  @Override
  public BotStatus status() {
    return new BotStatus(false, false, null, 0);
  }
}
