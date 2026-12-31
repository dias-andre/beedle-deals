package promo.bot.beedle_deals.ai;


import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;
import promo.bot.beedle_deals.model.GeneratedCopy;
import promo.bot.beedle_deals.model.IntegrationProvider;
import promo.bot.beedle_deals.model.ProductModel;
import promo.bot.beedle_deals.service.IntegrationService;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Sends each request to the AI chosen in the panel, so changing it does not need a restart. */
@Service
@Primary
public class LlmRouter implements LlmGenerator {
  private final IntegrationService integrations;
  private final Map<IntegrationProvider, LlmGenerator> generators = new EnumMap<>(IntegrationProvider.class);

  public LlmRouter(IntegrationService integrations, List<LlmGenerator> generators) {
    this.integrations = integrations;
    generators.forEach(generator -> this.generators.put(((AiConnection) generator).provider(), generator));
  }

  @Override
  public String generateCanonicalSlug(String rawTitle) {
    return active().generateCanonicalSlug(rawTitle);
  }

  @Override
  public GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt) {
    return active().generateSalesCopy(product, categoryPrompt);
  }

  private LlmGenerator active() {
    return generators.get(integrations.activeAi());
  }
}
