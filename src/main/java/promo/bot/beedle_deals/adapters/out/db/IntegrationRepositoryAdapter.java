package promo.bot.beedle_deals.adapters.out.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import promo.bot.beedle_deals.core.domain.Integration;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.ports.IntegrationRepositoryPort;

import java.util.Optional;

@Repository
public class IntegrationRepositoryAdapter implements IntegrationRepositoryPort {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Integration save(Integration integration) {
    Integration saved = entityManager.merge(integration);
    // Flush now, so that a database error comes before the new token is used.
    entityManager.flush();
    return saved;
  }

  @Override
  public Optional<Integration> find(IntegrationProvider provider) {
    return Optional.ofNullable(entityManager.find(Integration.class, provider));
  }

  @Override
  public void delete(Integration integration) {
    entityManager.remove(integration);
    entityManager.flush();
  }
}
