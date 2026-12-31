package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.Delivery;

import java.util.List;
import java.util.UUID;

public interface DeliveryRepositoryPort {
  Delivery save(Delivery delivery);

  boolean exists(UUID dealId, UUID botId, String channelExternalId);

  /** Most recent first, with the deal and the product already loaded. */
  List<Delivery> findLatest(int offset, int limit);

  long count();
}
