package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.ProductModel;

public interface LlmGeneratorPort {
  String generateCanonicalSlug(String rawTitle);

  GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt);
}
