package promo.bot.beedle_deals.core.ports;

import java.util.Optional;

import promo.bot.beedle_deals.core.domain.ProductModel;

public interface ProductRepositoryPort {
  ProductModel create(ProductModel product);

  ProductModel update(ProductModel product);

  Optional<ProductModel> getByCanonicalSlug(String slug);

  boolean delete(ProductModel product);
}
