package promo.bot.beedle_deals.adapters.out.db;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.ports.ProductRepositoryPort;

@Repository
public class ProductRepositoryAdapter implements ProductRepositoryPort {
  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public ProductModel create(ProductModel product) {
    this.entityManager.persist(product);
    return product;
  }

  @Override
  public ProductModel update(ProductModel product) {
    this.entityManager.merge(product);
    return product;
  }

  @Override
  public boolean delete(ProductModel product) {
    int affectedLines = entityManager.createQuery(
        "DELETE FROM ProductModel p WHERE p.id = :productId").setParameter("productId", product.getId())
        .executeUpdate();
    return affectedLines > 0;
  }

  @Override
  public Optional<ProductModel> getByCanonicalSlug(String slug) {
    ProductModel product = this.entityManager
        .createQuery("SELECT p FROM ProductModel p WHERE p.canonicalSlug = :slug", ProductModel.class)
        .setParameter("slug", slug).getSingleResultOrNull();

    return Optional.ofNullable(product);
  }
}
