package promo.bot.beedle_deals.adapters.out.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import promo.bot.beedle_deals.core.domain.ApiKey;
import promo.bot.beedle_deals.core.ports.ApiKeyRepositoryPort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ApiKeyRepositoryAdapter implements ApiKeyRepositoryPort {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public ApiKey save(ApiKey apiKey) {
    entityManager.persist(apiKey);
    return apiKey;
  }

  @Override
  public Optional<ApiKey> findById(UUID id) {
    return Optional.ofNullable(entityManager.find(ApiKey.class, id));
  }

  @Override
  public Optional<ApiKey> findByHash(String keyHash) {
    ApiKey apiKey = entityManager.createQuery("SELECT k FROM ApiKey k WHERE k.keyHash = :hash", ApiKey.class)
        .setParameter("hash", keyHash)
        .getSingleResultOrNull();
    return Optional.ofNullable(apiKey);
  }

  @Override
  public List<ApiKey> findAll() {
    return entityManager.createQuery("SELECT k FROM ApiKey k ORDER BY k.createdAt DESC, k.id DESC", ApiKey.class)
        .getResultList();
  }
}
