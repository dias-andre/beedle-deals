package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.model.Integration;
import promo.bot.beedle_deals.model.IntegrationProvider;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class IntegrationRepository {

  @PersistenceContext
  private EntityManager entityManager;
  public Integration save(Integration integration) {
    Integration saved = entityManager.merge(integration);
    // Flush now, so that a database error comes before the new token is used.
    entityManager.flush();
    return saved;
  }
  public Optional<Integration> find(IntegrationProvider provider) {
    return Optional.ofNullable(entityManager.find(Integration.class, provider));
  }
  public void delete(Integration integration) {
    entityManager.remove(integration);
    entityManager.flush();
  }
}
