package promo.bot.beedle_deals.ai;

import promo.bot.beedle_deals.model.GeneratedCopy;
import promo.bot.beedle_deals.model.ProductModel;


public interface LlmGenerator {
  String generateCanonicalSlug(String rawTitle);

  GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt);
}
