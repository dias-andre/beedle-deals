package promo.bot.beedle_deals.service;

import promo.bot.beedle_deals.ai.AiConnection;
import promo.bot.beedle_deals.exception.IntegrationUnavailableException;
import promo.bot.beedle_deals.exception.UnprocessableEntityException;
import promo.bot.beedle_deals.exception.UnreadableSecretException;
import promo.bot.beedle_deals.model.AiModel;
import promo.bot.beedle_deals.model.Integration;
import promo.bot.beedle_deals.model.IntegrationProvider;
import promo.bot.beedle_deals.model.IntegrationSettings;
import promo.bot.beedle_deals.model.IntegrationStatus;
import promo.bot.beedle_deals.repository.IntegrationRepository;
import promo.bot.beedle_deals.security.SecretCipher;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import promo.bot.beedle_deals.model.IntegrationStatus.Source;
import promo.bot.beedle_deals.model.IntegrationStatus.StoredToken;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class IntegrationService {
  private static final Logger log = LoggerFactory.getLogger(IntegrationService.class);

  private record Problem(String message, boolean canRetry) {
  }

  private record Current(IntegrationSettings settings, Source source, String problem) {
  }

  private final IntegrationRepository repository;
  private final SecretCipher cipher;
  private final Map<IntegrationProvider, AiConnection> adapters = new EnumMap<>(IntegrationProvider.class);
  private final Map<IntegrationProvider, IntegrationSettings> environment;
  private final Map<IntegrationProvider, Problem> problems = new ConcurrentHashMap<>();

  /** {@code environment} has an entry for every provider and is used when the panel has no value. */
  public IntegrationService(IntegrationRepository repository, SecretCipher cipher,
      List<AiConnection> adapters, Map<IntegrationProvider, IntegrationSettings> environment) {
    this.repository = repository;
    this.cipher = cipher;
    this.environment = environment;
    adapters.forEach(adapter -> this.adapters.put(adapter.provider(), adapter));
  }
  @Transactional
  public List<IntegrationStatus> list() {
    return adapters.keySet().stream().map(this::status).toList();
  }
  @Transactional
  public IntegrationStatus get(IntegrationProvider provider) {
    return status(provider);
  }
  /**
   * Checks the settings with the service, stores them and starts to use them. What is null or blank keeps its
   * current value, so without any value it only tests the connection. Nothing changes when the service refuses.
   */
  @Transactional
  public synchronized IntegrationStatus update(IntegrationProvider provider, String token, String model) {
    IntegrationSettings current = current(provider).settings();
    String newToken = clean(token);
    String newModel = clean(model);
    var settings = new IntegrationSettings(newToken != null ? newToken : current.token(),
        newModel != null ? newModel : current.model());
    if (!settings.hasToken()) {
      throw new UnprocessableEntityException("Paste the token first");
    }
    if (settings.token().chars().anyMatch(c -> c <= ' ' || c > '~')) {
      throw new UnprocessableEntityException("The token has spaces or characters that do not belong in it. Copy it again");
    }

    if (newToken != null || newModel != null) {
      Integration integration = repository.find(provider).orElseGet(() -> new Integration(provider));
      if (newToken != null) {
        integration.changeToken(cipher.encrypt(newToken, provider.name()),
            newToken.substring(Math.max(0, newToken.length() - 4)));
      }
      if (newModel != null) {
        integration.changeModel(newModel);
      }
      repository.save(integration);
    }
    // Last, because a refusal rolls back what was stored.
    adapters.get(provider).connect(settings);
    problems.remove(provider);
    return status(provider);
  }
  /** Forgets what the panel configured and goes back to the environment variables, if they are set. */
  @Transactional
  public synchronized IntegrationStatus remove(IntegrationProvider provider) {
    repository.find(provider).ifPresent(repository::delete);
    adapters.get(provider).disconnect();
    connect(provider);
    return status(provider);
  }
  /** Makes this AI the one that writes the posts. It must have a token. */
  @Transactional
  public synchronized IntegrationStatus activate(IntegrationProvider provider) {
    if (!current(provider).settings().hasToken()) {
      throw new UnprocessableEntityException("Paste the token first");
    }
    // The others first, because the database accepts a single active AI.
    llmProviders().stream()
        .filter(other -> other != provider)
        .forEach(other -> repository.find(other).filter(Integration::isActive).ifPresent(integration -> {
          integration.changeActive(false);
          repository.save(integration);
        }));
    Integration chosen = repository.find(provider).orElseGet(() -> new Integration(provider));
    chosen.changeActive(true);
    repository.save(chosen);
    return status(provider);
  }
  /** The chosen AI. Without a choice, or when the chosen one has no token, the first that has one. */
  @Transactional
  public IntegrationProvider activeAi() {
    List<IntegrationProvider> configured = llmProviders().stream()
        .filter(provider -> current(provider).settings().hasToken())
        .toList();
    return configured.stream()
        .filter(provider -> repository.find(provider).map(Integration::isActive).orElse(false))
        .findFirst()
        .or(() -> configured.stream().findFirst())
        .orElse(IntegrationProvider.ANTHROPIC);
  }

  private List<IntegrationProvider> llmProviders() {
    return List.copyOf(adapters.keySet());
  }
  public List<AiModel> models(IntegrationProvider provider) {
    return adapters.get(provider).models();
  }
  /** Connects every configured service. Failures are recorded, not thrown. */
  @Transactional
  public synchronized void connectAll() {
    adapters.keySet().forEach(this::connect);
  }
  /** Connects again the services that could not be reached. */
  @Transactional
  public synchronized void retryUnavailable() {
    problems.entrySet().stream()
        .filter(entry -> entry.getValue().canRetry())
        .map(Map.Entry::getKey)
        .toList()
        .forEach(this::connect);
  }

  private void connect(IntegrationProvider provider) {
    problems.remove(provider);
    IntegrationSettings settings = current(provider).settings();
    if (!settings.hasToken()) {
      log.warn("{} has no token: configure it in the Integrations screen of the panel", provider);
      return;
    }
    try {
      adapters.get(provider).connect(settings);
    } catch (RuntimeException e) {
      log.warn("Could not connect {}: {}", provider, e.getMessage());
      problems.put(provider, new Problem(e.getMessage(), e instanceof IntegrationUnavailableException));
    }
  }

  private IntegrationStatus status(IntegrationProvider provider) {
    Current current = current(provider);
    Problem problem = problems.get(provider);
    String token = current.settings().token();
    String lastFour = current.source() == Source.NONE ? null : token.substring(Math.max(0, token.length() - 4));
    return new IntegrationStatus(provider, current.source(), lastFour, current.settings().model(),
        current.problem() != null ? current.problem() : problem == null ? null : problem.message(),
        provider == activeAi(),
        repository.find(provider)
            .filter(stored -> stored.getEncryptedToken() != null)
            .map(stored -> new StoredToken(stored.getLastFour(), stored.getUpdatedAt()))
            .orElse(null));
  }

  private Current current(IntegrationProvider provider) {
    IntegrationSettings fallback = environment.get(provider);
    Integration stored = repository.find(provider).orElse(null);
    String model = stored != null && stored.getModel() != null ? stored.getModel() : fallback.model();
    String problem = null;
    if (stored != null && stored.getEncryptedToken() != null) {
      try {
        String token = cipher.decrypt(stored.getEncryptedToken(), provider.name());
        return new Current(new IntegrationSettings(token, model), Source.PANEL, null);
      } catch (UnreadableSecretException e) {
        log.warn("The stored token of {} cannot be read", provider, e);
        problem = "The saved token ending in %s can no longer be read, because the encryption key of the server changed. Paste it again"
            .formatted(stored.getLastFour());
      }
    }
    return new Current(new IntegrationSettings(fallback.token(), model),
        fallback.hasToken() ? Source.ENVIRONMENT : Source.NONE, problem);
  }

  private static String clean(String value) {
    return value == null || value.isBlank() ? null : value.strip();
  }
}
