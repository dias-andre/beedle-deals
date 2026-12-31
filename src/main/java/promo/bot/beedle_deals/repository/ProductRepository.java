package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.model.ProductModel;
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
  public Optional<ProductModel> getByCanonicalSlug(String slug) {
    ProductModel product = this.entityManager
        .createQuery("SELECT p FROM ProductModel p WHERE p.canonicalSlug = :slug", ProductModel.class)
        .setParameter("slug", slug).getSingleResultOrNull();

    return Optional.ofNullable(product);
  }
}
