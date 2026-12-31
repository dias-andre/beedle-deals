package promo.bot.beedle_deals.adapters.out.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import promo.bot.beedle_deals.core.domain.Bot;
import promo.bot.beedle_deals.core.ports.BotRepositoryPort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BotRepositoryAdapter implements BotRepositoryPort {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Bot save(Bot bot) {
    Bot saved = entityManager.merge(bot);
    entityManager.flush();
    return saved;
  }

  @Override
  public Optional<Bot> find(UUID id) {
    return Optional.ofNullable(entityManager.find(Bot.class, id));
  }

  @Override
  public List<Bot> list() {
    return entityManager.createQuery("SELECT b FROM Bot b ORDER BY b.createdAt, b.id", Bot.class).getResultList();
  }

  @Override
  public void delete(Bot bot) {
    entityManager.remove(entityManager.contains(bot) ? bot : entityManager.merge(bot));
    entityManager.flush();
  }
}
