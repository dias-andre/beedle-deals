package promo.bot.beedle_deals.service;

import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.ai.LlmGenerator;
import promo.bot.beedle_deals.model.Deal;
import promo.bot.beedle_deals.model.DealRequest;
import promo.bot.beedle_deals.model.ProductModel;
import promo.bot.beedle_deals.repository.DealRepository;
import promo.bot.beedle_deals.repository.ProductRepository;
import jakarta.transaction.Transactional;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/** Finds or creates the deal and its message, before anything is posted. */
@Service
public class DealPreparation {
  private final ProductRepository products;
  private final DealRepository deals;
  private final LlmGenerator llm;

  public DealPreparation(ProductRepository products, DealRepository deals, LlmGenerator llm) {
    this.products = products;
    this.deals = deals;
    this.llm = llm;
  }

  @Transactional
  public Deal prepare(DealRequest request) {
    String store = request.store();
    String externalId = request.externalId() == null || request.externalId().isBlank() ? null : request.externalId();
    String titleKey = titleKey(request.productName());

    // The AI is only asked about what neither the id of the store nor the title can tell.
    ProductModel product = (externalId == null ? Optional.<ProductModel>empty() : deals.findProduct(store, externalId))
        .or(() -> products.findByTitle(store, titleKey))
        .orElseGet(() -> identify(request));
    if (!titleKey.isEmpty() && products.findByTitle(store, titleKey).isEmpty()) {
      products.addTitle(store, titleKey, product);
    }

    Optional<Deal> existing = externalId != null
        ? deals.findByKey(store, externalId, request.priceInCents())
        : deals.findByProduct(store, product.getId(), request.priceInCents());
    Deal deal = existing.orElseGet(() -> new Deal(product, store,
        // Falls back to the canonical slug when the caller did not send the store's own product id.
        externalId != null ? externalId : product.getCanonicalSlug(), request.priceInCents()));
    deal.update(request.affiliateUrl(), request.imageUrl(), request.discountPercent());
    return existing.isPresent() ? deal : deals.create(deal);
  }

  private ProductModel identify(DealRequest request) {
    String slug = llm.generateCanonicalSlug(request.productName());
    return products.getByCanonicalSlug(slug).orElseGet(() -> createProduct(request, slug));
  }

  // "S24+" and "S24" are different products.
  private static String titleKey(String title) {
    return title == null ? "" : toSlug(title.replace("+", " plus "));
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
