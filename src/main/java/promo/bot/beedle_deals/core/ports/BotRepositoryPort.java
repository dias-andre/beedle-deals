package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.Bot;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BotRepositoryPort {
  Bot save(Bot bot);

  Optional<Bot> find(UUID id);

  /** Oldest first. */
  List<Bot> list();

  void delete(Bot bot);
}
