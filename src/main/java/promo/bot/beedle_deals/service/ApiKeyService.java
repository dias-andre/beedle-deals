package promo.bot.beedle_deals.service;

import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.exception.NotFoundException;
import promo.bot.beedle_deals.model.ApiKey;
import promo.bot.beedle_deals.model.NewApiKey;
import promo.bot.beedle_deals.repository.ApiKeyRepository;
import jakarta.transaction.Transactional;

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

@Service
public class ApiKeyService {
  private static final String KEY_START = "bdl_";
  private static final int KEY_BYTES = 32;
  private static final int PREFIX_LENGTH = KEY_START.length() + 6;
  // Avoids a write on every request.
  private static final Duration LAST_USED_PRECISION = Duration.ofMinutes(1);

  private final ApiKeyRepository repository;
  private final SecureRandom random = new SecureRandom();

  public ApiKeyService(ApiKeyRepository repository) {
    this.repository = repository;
  }
  @Transactional
  public NewApiKey create(String name) {
    byte[] bytes = new byte[KEY_BYTES];
    random.nextBytes(bytes);
    String key = KEY_START + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    ApiKey apiKey = repository.save(
        new ApiKey(name.strip(), hash(key), key.substring(0, PREFIX_LENGTH), OffsetDateTime.now()));
    return new NewApiKey(apiKey, key);
  }
  /** Revoked keys included. */
  @Transactional
  public List<ApiKey> list() {
    return repository.findAll();
  }
  @Transactional
  public void revoke(UUID id) {
    repository.findById(id)
        .orElseThrow(() -> new NotFoundException("API key %s not found".formatted(id)))
        .revoke(OffsetDateTime.now());
  }
  /** Empty when the key is unknown or revoked. */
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
