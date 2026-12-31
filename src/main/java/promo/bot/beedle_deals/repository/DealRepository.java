package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.model.Deal;
import promo.bot.beedle_deals.model.ProductModel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DealRepository {

  @PersistenceContext
  private EntityManager entityManager;
  public Deal create(Deal deal) {
    try {
      entityManager.persist(deal);
      entityManager.flush();
    } catch (ConstraintViolationException e) {
      throw new AlreadyExistsException("This deal conflicts with one that was just sent");
    }
    return deal;
  }
  /** With the product already loaded. */
  public Optional<Deal> find(UUID id) {
    return Optional.ofNullable(entityManager
        .createQuery("SELECT d FROM Deal d JOIN FETCH d.product WHERE d.id = :id", Deal.class)
        .setParameter("id", id)
        .getSingleResultOrNull());
  }
  /** The product of the latest deal that the store announced with this id. */
  public Optional<ProductModel> findProduct(String store, String externalId) {
    return entityManager
        .createQuery("SELECT d.product FROM Deal d WHERE d.store = :store AND d.externalId = :externalId "
            + "ORDER BY d.createdAt DESC", ProductModel.class)
        .setParameter("store", store)
        .setParameter("externalId", externalId)
        .setMaxResults(1)
        .getResultStream()
        .findFirst();
  }

  /** For requests without the id of the store. */
  public Optional<Deal> findByProduct(String store, UUID productId, Integer priceInCents) {
    return entityManager
        .createQuery("SELECT d FROM Deal d WHERE d.store = :store AND d.product.id = :product "
            + "AND d.priceInCents = :price ORDER BY d.createdAt DESC", Deal.class)
        .setParameter("store", store)
        .setParameter("product", productId)
        .setParameter("price", priceInCents)
        .setMaxResults(1)
        .getResultStream()
        .findFirst();
  }

  public Optional<Deal> findByKey(String store, String externalId, Integer priceInCents) {
    return Optional.ofNullable(entityManager
        .createQuery("SELECT d FROM Deal d WHERE d.store = :store AND d.externalId = :externalId "
            + "AND d.priceInCents = :price", Deal.class)
        .setParameter("store", store)
        .setParameter("externalId", externalId)
        .setParameter("price", priceInCents)
        .getSingleResultOrNull());
  }
}
