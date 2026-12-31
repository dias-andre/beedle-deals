package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.ApiKey;
import promo.bot.beedle_deals.core.domain.NewApiKey;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.ports.ApiKeyRepositoryPort;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ApiKeyApplication implements ApiKeyUseCases {
  private static final String KEY_START = "bdl_";
  private static final int KEY_BYTES = 32;
  private static final int PREFIX_LENGTH = KEY_START.length() + 6;
  // Avoids a write on every request.
  private static final Duration LAST_USED_PRECISION = Duration.ofMinutes(1);

  private final ApiKeyRepositoryPort repository;
  private final SecureRandom random = new SecureRandom();

  public ApiKeyApplication(ApiKeyRepositoryPort repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public NewApiKey create(String name) {
    byte[] bytes = new byte[KEY_BYTES];
    random.nextBytes(bytes);
    String key = KEY_START + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    ApiKey apiKey = repository.save(
        new ApiKey(name.strip(), hash(key), key.substring(0, PREFIX_LENGTH), OffsetDateTime.now()));
    return new NewApiKey(apiKey, key);
  }

  @Override
  @Transactional
  public List<ApiKey> list() {
    return repository.findAll();
  }

  @Override
  @Transactional
  public void revoke(UUID id) {
    repository.findById(id)
        .orElseThrow(() -> new NotFoundException("API key %s not found".formatted(id)))
        .revoke(OffsetDateTime.now());
  }

  @Override
  @Transactional
  public Optional<ApiKey> authenticate(String key) {
    Optional<ApiKey> found = repository.findByHash(hash(key)).filter(apiKey -> !apiKey.isRevoked());
    found.ifPresent(apiKey -> {
      OffsetDateTime now = OffsetDateTime.now();
      if (apiKey.getLastUsedAt() == null || apiKey.getLastUsedAt().isBefore(now.minus(LAST_USED_PRECISION))) {
        apiKey.markUsed(now);
      }
    });
    return found;
  }

  // Keys are long and random, so they do not need the slow hash used for passwords.
  private static String hash(String key) {
    try {
      byte[] digest = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
