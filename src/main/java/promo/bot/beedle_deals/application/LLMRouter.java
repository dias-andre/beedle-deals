package promo.bot.beedle_deals.application;

import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.ports.IntegrationPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Sends each request to the AI chosen in the panel, so changing it does not need a restart. */
public class LLMRouter implements LLMGeneratorPort {
  private final IntegrationUseCases integrations;
  private final Map<IntegrationProvider, LLMGeneratorPort> generators = new EnumMap<>(IntegrationProvider.class);

  public LLMRouter(IntegrationUseCases integrations, List<LLMGeneratorPort> generators) {
    this.integrations = integrations;
    generators.forEach(generator -> this.generators.put(((IntegrationPort) generator).provider(), generator));
  }

  @Override
  public String generateCanonicalSlug(String rawTitle) {
    return active().generateCanonicalSlug(rawTitle);
  }

  @Override
  public GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt) {
    return active().generateSalesCopy(product, categoryPrompt);
  }

  private LLMGeneratorPort active() {
    return generators.get(integrations.activeAi());
  }
}
