package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.ApiKey;
import promo.bot.beedle_deals.core.domain.NewApiKey;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyUseCases {
  NewApiKey create(String name);

  /** Revoked keys included. */
  List<ApiKey> list();

  void revoke(UUID id);

  /** Empty when the key is unknown or revoked. */
  Optional<ApiKey> authenticate(String key);
}
