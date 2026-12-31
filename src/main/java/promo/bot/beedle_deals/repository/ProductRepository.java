package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.model.ProductModel;
import promo.bot.beedle_deals.model.ProductTitle;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class ProductRepository {
  @PersistenceContext
  private EntityManager entityManager;
  public ProductModel create(ProductModel product) {
    this.entityManager.persist(product);
    return product;
  }
  public ProductModel update(ProductModel product) {
    this.entityManager.merge(product);
    return product;
  }
  public boolean delete(ProductModel product) {
    int affectedLines = entityManager.createQuery(
        "DELETE FROM ProductModel p WHERE p.id = :productId").setParameter("productId", product.getId())
        .executeUpdate();
    return affectedLines > 0;
  }
  public Optional<ProductModel> findByTitle(String store, String titleKey) {
    return Optional.ofNullable(entityManager
        .createQuery("SELECT t.product FROM ProductTitle t WHERE t.store = :store AND t.titleKey = :key",
            ProductModel.class)
        .setParameter("store", store)
        .setParameter("key", titleKey)
        .getSingleResultOrNull());
  }

  public void addTitle(String store, String titleKey, ProductModel product) {
    entityManager.persist(new ProductTitle(store, titleKey, product));
  }

  public Optional<ProductModel> getByCanonicalSlug(String slug) {
    ProductModel product = this.entityManager
        .createQuery("SELECT p FROM ProductModel p WHERE p.canonicalSlug = :slug", ProductModel.class)
        .setParameter("slug", slug).getSingleResultOrNull();

    return Optional.ofNullable(product);
  }
}
