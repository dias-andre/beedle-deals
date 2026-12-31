package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import promo.bot.beedle_deals.core.domain.Bot;
import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.BotSummary;
import promo.bot.beedle_deals.core.domain.BotsStatus;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.exceptions.ConflictException;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.exceptions.UnreadableSecretException;
import promo.bot.beedle_deals.core.ports.BotPlatformPort;
import promo.bot.beedle_deals.core.ports.BotRepositoryPort;
import promo.bot.beedle_deals.core.ports.BotSession;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.ports.SecretCipherPort;
import promo.bot.beedle_deals.core.usecases.BotUseCases;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Keeps one session for each bot, and sends through the one that is asked for. */
public class BotApplication implements BotUseCases, NotificationServicePort {
  private static final Logger log = LoggerFactory.getLogger(BotApplication.class);
  private static final int MAX_NAME_LENGTH = 50;

  private record Problem(String message, boolean canRetry) {
  }

  private final BotRepositoryPort repository;
  private final GroupRepositoryPort channels;
  private final SecretCipherPort cipher;
  private final Map<BotPlatform, BotPlatformPort> platforms = new EnumMap<>(BotPlatform.class);
  private final Map<UUID, BotSession> sessions = new ConcurrentHashMap<>();
  private final Map<UUID, Problem> problems = new ConcurrentHashMap<>();

  public BotApplication(BotRepositoryPort repository, GroupRepositoryPort channels, SecretCipherPort cipher,
      List<BotPlatformPort> platforms) {
    this.repository = repository;
    this.channels = channels;
    this.cipher = cipher;
    platforms.forEach(platform -> this.platforms.put(platform.platform(), platform));
  }

  @Override
  @Transactional
  public List<BotSummary> list() {
    return repository.list().stream().map(this::summary).toList();
  }

  @Override
  @Transactional
  public BotsStatus status() {
    var bots = list();
    return new BotsStatus(bots.size(), (int) bots.stream().filter(BotSummary::connected).count());
  }

  @Override
  @Transactional
  public synchronized BotSummary add(BotPlatform platform, String name, String token) {
    if (platform == null || !platforms.containsKey(platform)) {
      throw new UnprocessableEntityException("Choose the platform of the bot");
    }
    Bot bot = new Bot(platform, checkName(name));
    String newToken = checkToken(token, null);
    start(bot, newToken);
    return summary(bot);
  }

  @Override
  @Transactional
  public synchronized BotSummary update(UUID id, String name, String token) {
    Bot bot = find(id);
    if (name != null && !name.isBlank()) {
      bot.rename(checkName(name));
      repository.save(bot);
      if (token == null || token.isBlank()) {
        return summary(bot);
      }
    }
    start(bot, token == null || token.isBlank() ? storedToken(bot) : checkToken(token, id));
    return summary(bot);
  }

  @Override
  @Transactional
  public synchronized void remove(UUID id) {
    Bot bot = find(id);
    channels.deleteByBot(id);
    repository.delete(bot);
    close(sessions.remove(id));
    problems.remove(id);
  }

  @Override
  @Transactional
  public synchronized void connectAll() {
    repository.list().forEach(this::connect);
  }

  @Override
  @Transactional
  public synchronized void retryUnavailable() {
    problems.entrySet().stream()
        .filter(entry -> entry.getValue().canRetry())
        .map(Map.Entry::getKey)
        .toList()
        .forEach(id -> repository.find(id).ifPresent(this::connect));
  }

  @Override
  public void send(UUID botId, Deal deal, String channelExternalId) {
    BotSession session = sessions.get(botId);
    if (session == null) {
      throw new NotificationDeliveryException("This bot is not connected. Check it in the Integrations screen");
    }
    session.send(deal, channelExternalId);
  }

  private void connect(Bot bot) {
    problems.remove(bot.getId());
    if (bot.getEncryptedToken() == null) {
      return;
    }
    try {
      BotSession session = platforms.get(bot.getPlatform()).connect(storedToken(bot), bot.getId());
      close(sessions.put(bot.getId(), session));
    } catch (RuntimeException e) {
      log.warn("Could not connect the bot {}: {}", bot.getName(), e.getMessage());
      problems.put(bot.getId(), new Problem(e.getMessage(), e instanceof IntegrationUnavailableException));
    }
  }

  // The new session is opened first, so that a refused token leaves the previous one in use.
  private void start(Bot bot, String token) {
    BotSession session = platforms.get(bot.getPlatform()).connect(token, bot.getId());
    try {
      bot.changeToken(cipher.encrypt(token, secretName(bot)), token.substring(Math.max(0, token.length() - 4)));
      repository.save(bot);
    } catch (RuntimeException e) {
      close(session);
      throw e;
    }
    close(sessions.put(bot.getId(), session));
    problems.remove(bot.getId());
  }

  private String storedToken(Bot bot) {
    if (bot.getEncryptedToken() == null) {
      throw new UnprocessableEntityException("Paste the token first");
    }
    try {
      return cipher.decrypt(bot.getEncryptedToken(), secretName(bot));
    } catch (UnreadableSecretException e) {
      throw new UnprocessableEntityException(
          "The saved token ending in %s can no longer be read. Paste it again".formatted(bot.getLastFour()));
    }
  }

  private String checkToken(String token, UUID ownBot) {
    if (token == null || token.isBlank()) {
      throw new UnprocessableEntityException("Paste the token first");
    }
    String clean = token.strip();
    if (clean.chars().anyMatch(c -> c <= ' ' || c > '~')) {
      throw new UnprocessableEntityException("The token has spaces or characters that do not belong in it. Copy it again");
    }
    // Two logins of the same bot would both answer its commands.
    for (Bot other : repository.list()) {
      if (!other.getId().equals(ownBot) && other.getEncryptedToken() != null && clean.equals(readable(other))) {
        throw new ConflictException("This token is already used by the bot %s".formatted(other.getName()));
      }
    }
    return clean;
  }

  private String readable(Bot bot) {
    try {
      return cipher.decrypt(bot.getEncryptedToken(), secretName(bot));
    } catch (UnreadableSecretException e) {
      return null;
    }
  }

  private static String checkName(String name) {
    if (name == null || name.isBlank() || name.strip().length() > MAX_NAME_LENGTH) {
      throw new UnprocessableEntityException("Give the bot a name of up to 50 characters");
    }
    return name.strip();
  }

  private static String secretName(Bot bot) {
    return "bot:" + bot.getId();
  }

  private Bot find(UUID id) {
    return repository.find(id).orElseThrow(() -> new NotFoundException("Bot not found"));
  }

  private static void close(BotSession session) {
    if (session != null) {
      session.close();
    }
  }

  private BotSummary summary(Bot bot) {
    BotSession session = sessions.get(bot.getId());
    BotStatus status = session == null ? new BotStatus(false, null, 0) : session.status();
    Problem problem = problems.get(bot.getId());
    return new BotSummary(bot.getId(), bot.getPlatform(), bot.getName(), bot.getLastFour(), bot.getCreatedAt(),
        status.connected(), status.name(), status.servers(), problem == null ? null : problem.message());
  }
}
