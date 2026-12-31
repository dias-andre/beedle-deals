package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.model.ApiKey;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ApiKeyRepository {

  @PersistenceContext
  private EntityManager entityManager;
  public ApiKey save(ApiKey apiKey) {
    entityManager.persist(apiKey);
    return apiKey;
  }
  public Optional<ApiKey> findById(UUID id) {
    return Optional.ofNullable(entityManager.find(ApiKey.class, id));
  }
  public Optional<ApiKey> findByHash(String keyHash) {
    ApiKey apiKey = entityManager.createQuery("SELECT k FROM ApiKey k WHERE k.keyHash = :hash", ApiKey.class)
        .setParameter("hash", keyHash)
        .getSingleResultOrNull();
    return Optional.ofNullable(apiKey);
  }
  /** Most recent first. */
  public List<ApiKey> findAll() {
    return entityManager.createQuery("SELECT k FROM ApiKey k ORDER BY k.createdAt DESC, k.id DESC", ApiKey.class)
        .getResultList();
  }
}
