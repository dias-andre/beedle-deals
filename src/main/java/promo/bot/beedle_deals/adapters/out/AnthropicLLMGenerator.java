package promo.bot.beedle_deals.adapters.out;

import java.text.Normalizer;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.LLMStatus;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;

/**
 * Outbound adapter that implements {@link LLMGeneratorPort} using the Anthropic
 * Messages API.
 */
@Service
public class AnthropicLLMGenerator implements LLMGeneratorPort {
  // Matches the VARCHAR(100) size of products.canonical_slug (migration V4).
  private static final int MAX_SLUG_LENGTH = 100;
  private static final long SLUG_MAX_TOKENS = 100L;
  private static final long COPY_MAX_TOKENS = 1024L;

  private static final String SLUG_SYSTEM_PROMPT = """
      You normalize e-commerce product titles into canonical slugs, so that the same product \
      listed with different titles always yields the same slug.
      Rules:
      - Keep only brand, product line, model and key specs (capacity, size, color only if it defines the product).
      - Drop marketing words, promotions, seller names and filler.
      - Lowercase ASCII, words separated by single hyphens, no accents or special characters.
      - Reply with the slug only, nothing else.""";

  private static final String COPY_SYSTEM_PROMPT = """
      You write short promotional copy in Brazilian Portuguese for deal-alert chat channels (Discord).
      Reply with a single JSON object and nothing else, in this shape:
      {"title": "<catchy title, max 80 characters>", "description": "<1 to 3 short sentences, max 300 characters>"}
      Be enthusiastic but honest: never invent prices, discounts, specs or stock claims. Do not include links.""";

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final String apiKey;
  private final String model;
  private volatile AnthropicClient client;

  public AnthropicLLMGenerator(
      @Value("${ANTHROPIC_API_KEY:}") String apiKey,
      @Value("${ANTHROPIC_MODEL:claude-opus-5-5}") String model) {
    this.apiKey = apiKey;
    this.model = model;
  }

  @Override
  public String generateCanonicalSlug(String rawTitle) {
    String answer = ask(SLUG_SYSTEM_PROMPT, "Product title: " + rawTitle, SLUG_MAX_TOKENS);
    String slug = sanitizeSlug(answer);
    if (slug.isEmpty()) {
      throw new UnprocessableEntityException("Could not generate a canonical slug for '%s'".formatted(rawTitle));
    }
    return slug;
  }

  @Override
  public GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt) {
    String name = product.getName() != null ? product.getName() : product.getCanonicalSlug();
    String prompt = "Product: %s\nCategory: %s".formatted(name, categoryPrompt);
    String answer = ask(COPY_SYSTEM_PROMPT, prompt, COPY_MAX_TOKENS);

    try {
      JsonNode json = objectMapper.readTree(extractJson(answer));
      String title = json.path("title").asText("").trim();
      String description = json.path("description").asText("").trim();
      if (title.isEmpty()) {
        throw new IllegalStateException("missing title");
      }
      return new GeneratedCopy(truncate(title, 255), description);
    } catch (Exception e) {
      throw new UnprocessableEntityException("Invalid sales copy returned by the LLM: " + e.getMessage());
    }
  }

  @Override
  public LLMStatus status() {
    return new LLMStatus(!apiKey.isBlank(), model);
  }

  private String ask(String systemPrompt, String userPrompt, long maxTokens) {
    MessageCreateParams params = MessageCreateParams.builder()
        .model(this.model)
        .maxTokens(maxTokens)
        .system(systemPrompt)
        .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.LOW).build())
        .addUserMessage(userPrompt)
        .build();

    Message response = client().messages().create(params);
    return response.content().stream()
        .flatMap(block -> block.text().stream())
        .map(text -> text.text())
        .reduce("", String::concat)
        .trim();
  }

  private AnthropicClient client() {
    AnthropicClient local = this.client;
    if (local == null) {
      synchronized (this) {
        if (this.client == null) {
          // Falls back to ANTHROPIC_API_KEY / `ant auth login` credentials when no key is configured.
          this.client = apiKey.isBlank()
              ? AnthropicOkHttpClient.fromEnv()
              : AnthropicOkHttpClient.builder().apiKey(apiKey).build();
        }
        local = this.client;
      }
    }
    return local;
  }

  static String sanitizeSlug(String raw) {
    String slug = Normalizer.normalize(raw, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "-")
        .replaceAll("^-+|-+$", "");
    return truncate(slug, MAX_SLUG_LENGTH).replaceAll("-+$", "");
  }

  /** Strips optional markdown code fences around the JSON object. */
  private static String extractJson(String text) {
    int start = text.indexOf('{');
    int end = text.lastIndexOf('}');
    return (start >= 0 && end > start) ? text.substring(start, end + 1) : text;
  }

  private static String truncate(String value, int max) {
    return value.length() <= max ? value : value.substring(0, max);
  }
}
