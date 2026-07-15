package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.NotificationRequestData;

public interface PostDealUseCase {
  void execute(NotificationRequestData notificationData);
}
