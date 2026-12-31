package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.domain.DealRequest;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.ports.DealRepositoryPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.ProductRepositoryPort;

import java.text.Normalizer;
import java.util.Locale;

/** Finds or creates the deal and its message, before anything is posted. */
public class DealPreparation {
  private final ProductRepositoryPort products;
  private final DealRepositoryPort deals;
  private final LLMGeneratorPort llm;

  public DealPreparation(ProductRepositoryPort products, DealRepositoryPort deals, LLMGeneratorPort llm) {
    this.products = products;
    this.deals = deals;
    this.llm = llm;
  }

  @Transactional
  public Deal prepare(DealRequest request) {
    String slug = llm.generateCanonicalSlug(request.productName());
    // Falls back to the canonical slug when the caller did not send the store's own product id.
    String externalId = request.externalId() != null && !request.externalId().isBlank()
        ? request.externalId()
        : slug;

    Deal deal = deals.findByKey(request.store(), externalId, request.priceInCents()).orElse(null);
    boolean isNew = deal == null;
    if (isNew) {
      ProductModel product = products.getByCanonicalSlug(slug).orElseGet(() -> createProduct(request, slug));
      deal = new Deal(product, request.store(), externalId, request.priceInCents());
    }
    deal.update(request.affiliateUrl(), request.imageUrl(), request.discountPercent());
    return isNew ? deals.create(deal) : deal;
  }

  private ProductModel createProduct(DealRequest request, String slug) {
    ProductModel product = new ProductModel();
    product.setName(request.productName());
    product.setCanonicalSlug(slug);
    product.setTagSlug(toSlug(request.category()));

    var copy = llm.generateSalesCopy(product, request.category());
    product.setGeneratedTitle(copy.getTitle());
    product.setGeneratedDescription(copy.getDescription());
    products.create(product);
    return product;
  }

  private static String toSlug(String value) {
    if (value == null)
      return "";
    return Normalizer.normalize(value, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "-")
        .replaceAll("^-+|-+$", "");
  }
}
