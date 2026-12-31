package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.Deal;

import java.util.Optional;
import java.util.UUID;

public interface DealRepositoryPort {
  Deal create(Deal deal);

  /** With the product already loaded. */
  Optional<Deal> find(UUID id);

  Optional<Deal> findByKey(String store, String externalId, Integer priceInCents);
}
