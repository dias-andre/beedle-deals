package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.domain.PageResult;

public interface ListNotificationsUseCase {
  /** Most recent first. Pages start at 0. */
  PageResult<NotificationModel> list(int page, int size);
}
