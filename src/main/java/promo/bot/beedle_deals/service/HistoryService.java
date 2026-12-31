package promo.bot.beedle_deals.service;

import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.model.Delivery;
import promo.bot.beedle_deals.model.PageResult;
import promo.bot.beedle_deals.repository.DeliveryRepository;
import jakarta.transaction.Transactional;

@Service
public class HistoryService {
  private final DeliveryRepository repository;

  public HistoryService(DeliveryRepository repository) {
    this.repository = repository;
  }
  /** Most recent first. Pages start at 0. */
  @Transactional
  public PageResult<Delivery> list(int page, int size) {
    return new PageResult<>(repository.findLatest(page * size, size), repository.count());
  }
}
