package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.domain.PageResult;
import promo.bot.beedle_deals.core.ports.NotificationRepositoryPort;
import promo.bot.beedle_deals.core.usecases.ListNotificationsUseCase;

public class NotificationHistoryApplication implements ListNotificationsUseCase {
  private final NotificationRepositoryPort repository;

  public NotificationHistoryApplication(NotificationRepositoryPort repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public PageResult<NotificationModel> list(int page, int size) {
    return new PageResult<>(repository.findLatest(page * size, size), repository.count());
  }
}
