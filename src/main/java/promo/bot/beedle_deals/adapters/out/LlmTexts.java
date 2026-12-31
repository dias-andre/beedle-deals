package promo.bot.beedle_deals.adapters.out;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.text.Normalizer;
import java.util.Locale;

/** What every AI adapter asks for, and how it reads the answers. */
final class LlmTexts {
  // Matches the VARCHAR(100) size of products.canonical_slug (migration V4).
  private static final int MAX_SLUG_LENGTH = 100;
  private static final ObjectMapper MAPPER = new ObjectMapper();

  static final String SLUG_SYSTEM_PROMPT = """
      You normalize e-commerce product titles into canonical slugs, so that the same product \
      listed with different titles always yields the same slug.
      Rules:
      - Keep only brand, product line, model and key specs (capacity, size, color only if it defines the product).
      - Drop marketing words, promotions, seller names and filler.
      - Lowercase ASCII, words separated by single hyphens, no accents or special characters.
      - Reply with the slug only, nothing else.""";

  static final String COPY_SYSTEM_PROMPT = """
      You write short promotional copy in Brazilian Portuguese for deal-alert chat channels (Discord).
      Reply with a single JSON object and nothing else, in this shape:
      {"title": "<catchy title, max 80 characters>", "description": "<1 to 3 short sentences, max 300 characters>"}
      Be enthusiastic but honest: never invent prices, discounts, specs or stock claims. Do not include links.""";

  private LlmTexts() {
  }

  static String slugPrompt(String rawTitle) {
    return "Product title: " + rawTitle;
  }

  static String copyPrompt(ProductModel product, String categoryPrompt) {
    String name = product.getName() != null ? product.getName() : product.getCanonicalSlug();
    return "Product: %s\nCategory: %s".formatted(name, categoryPrompt);
  }

  static String toSlug(String answer, String rawTitle) {
    String slug = sanitizeSlug(answer);
    if (slug.isEmpty()) {
      throw new UnprocessableEntityException("Could not generate a canonical slug for '%s'".formatted(rawTitle));
    }
    return slug;
  }

  static GeneratedCopy toCopy(String answer) {
    try {
      JsonNode json = MAPPER.readTree(extractJson(answer));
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
