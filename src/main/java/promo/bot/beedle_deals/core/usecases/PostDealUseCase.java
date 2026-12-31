package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.NotificationRequestData;

public interface PostDealUseCase {
  /** {@code sender} is null when the request had no credentials, which only happens outside {@code prod}. */
  void execute(NotificationRequestData notificationData, DealSender sender);
}
