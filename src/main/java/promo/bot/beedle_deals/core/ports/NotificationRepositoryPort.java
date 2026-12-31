package promo.bot.beedle_deals.core.ports;

import java.util.List;
import java.util.Optional;

import promo.bot.beedle_deals.core.domain.NotificationModel;

public interface NotificationRepositoryPort {
  NotificationModel save(NotificationModel notification);

  NotificationModel update(NotificationModel notification);

  boolean delete(NotificationModel notification);

  Optional<NotificationModel> find(NotificationModel notification);

  boolean existsByDeal(String platform, String externalId, Integer priceInCents);

  /** Most recent first, with the product already loaded. */
  List<NotificationModel> findLatest(int offset, int limit);

  long count();
}
