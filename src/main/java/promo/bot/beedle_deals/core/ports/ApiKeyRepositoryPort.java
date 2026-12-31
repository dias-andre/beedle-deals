package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.ApiKey;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepositoryPort {
  ApiKey save(ApiKey apiKey);

  Optional<ApiKey> findById(UUID id);

  Optional<ApiKey> findByHash(String keyHash);

  /** Most recent first. */
  List<ApiKey> findAll();
}
