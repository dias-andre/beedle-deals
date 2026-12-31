package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.model.Bot;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BotRepository {

  @PersistenceContext
  private EntityManager entityManager;
  public Bot save(Bot bot) {
    Bot saved = entityManager.merge(bot);
    entityManager.flush();
    return saved;
  }
  public Optional<Bot> find(UUID id) {
    return Optional.ofNullable(entityManager.find(Bot.class, id));
  }
  /** Oldest first. */
  public List<Bot> list() {
    return entityManager.createQuery("SELECT b FROM Bot b ORDER BY b.createdAt, b.id", Bot.class).getResultList();
  }
  public void delete(Bot bot) {
    entityManager.remove(entityManager.contains(bot) ? bot : entityManager.merge(bot));
    entityManager.flush();
  }
}
