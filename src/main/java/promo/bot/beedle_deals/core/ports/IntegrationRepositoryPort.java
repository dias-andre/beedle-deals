package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.Integration;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;

import java.util.Optional;

public interface IntegrationRepositoryPort {
  Integration save(Integration integration);

  Optional<Integration> find(IntegrationProvider provider);

  void delete(Integration integration);
}
