package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.LLMStatus;
import promo.bot.beedle_deals.core.domain.ProductModel;

public interface LLMGeneratorPort {
  String generateCanonicalSlug(String rawTitle);

  GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt);

  LLMStatus status();
}
