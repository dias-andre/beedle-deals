package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.Delivery;
import promo.bot.beedle_deals.core.domain.PageResult;
import promo.bot.beedle_deals.core.ports.DeliveryRepositoryPort;
import promo.bot.beedle_deals.core.usecases.ListNotificationsUseCase;

public class NotificationHistoryApplication implements ListNotificationsUseCase {
  private final DeliveryRepositoryPort repository;

  public NotificationHistoryApplication(DeliveryRepositoryPort repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public PageResult<Delivery> list(int page, int size) {
    return new PageResult<>(repository.findLatest(page * size, size), repository.count());
  }
}
