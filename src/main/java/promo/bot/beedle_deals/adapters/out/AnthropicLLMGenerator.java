package promo.bot.beedle_deals.adapters.out;

import java.text.Normalizer;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.RequestOptions;
import com.anthropic.errors.AnthropicException;
import com.anthropic.errors.NotFoundException;
import com.anthropic.errors.PermissionDeniedException;
import com.anthropic.errors.UnauthorizedException;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.models.ModelInfo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import promo.bot.beedle_deals.core.domain.AiModel;
import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.IntegrationPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;

/**
 * Outbound adapter that implements {@link LLMGeneratorPort} using the Anthropic
 * Messages API.
 */
@Slf4j
@Service
public class AnthropicLLMGenerator implements LLMGeneratorPort, IntegrationPort {
  // Matches the VARCHAR(100) size of products.canonical_slug (migration V4).
  private static final int MAX_SLUG_LENGTH = 100;
  private static final Duration CHECK_TIMEOUT = Duration.ofSeconds(10);
  // Well above the size of the answers, because the thinking of the model counts too.
  private static final long SLUG_MAX_TOKENS = 2048L;
  private static final long COPY_MAX_TOKENS = 4096L;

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
  private record Connection(AnthropicClient client, String model) {
  }

  private volatile Connection connection;

  @Override
  public IntegrationProvider provider() {
    return IntegrationProvider.ANTHROPIC;
  }

  @Override
  public void connect(IntegrationSettings settings) {
    AnthropicClient client = AnthropicOkHttpClient.builder().apiKey(settings.token()).build();
    try {
      // Free of charge, and checks the key and the model at once.
      ModelInfo model = client.models().retrieve(settings.model(),
          RequestOptions.builder().timeout(CHECK_TIMEOUT).build());
      if (!isSupported(model)) {
        throw new UnprocessableEntityException("Beedle cannot use the model %s. Choose another one"
            .formatted(settings.model()));
      }
      replace(new Connection(client, settings.model()));
    } catch (UnauthorizedException | PermissionDeniedException e) {
      client.close();
      throw new UnprocessableEntityException("Anthropic refused this key. Copy it again or create another one");
    } catch (NotFoundException e) {
      client.close();
      throw new UnprocessableEntityException("The model %s is not available for this key. Choose another one"
          .formatted(settings.model()));
    } catch (AnthropicException e) {
      log.warn("Could not check the Anthropic key", e);
      client.close();
      throw new IntegrationUnavailableException("Could not reach Anthropic. Try again in a moment");
    } catch (RuntimeException e) {
      client.close();
      throw e;
    }
  }

  @Override
  public void disconnect() {
    replace(null);
  }

  @Override
  public List<AiModel> models() {
    Connection current = connection;
    if (current == null) {
      return List.of();
    }
    try {
      return current.client().models().list(RequestOptions.builder().timeout(CHECK_TIMEOUT).build())
          .autoPager().stream()
          .filter(AnthropicLLMGenerator::isSupported)
          .map(model -> new AiModel(model.id(), model.displayName()))
          .toList();
    } catch (AnthropicException e) {
      log.warn("Could not list the Anthropic models", e);
      throw new IntegrationUnavailableException("Could not list the models of Anthropic. Try again in a moment");
    }
  }

  // Every request asks for low effort, which older models refuse.
  private static boolean isSupported(ModelInfo model) {
    return model.capabilities().map(capabilities -> capabilities.effort().low().supported()).orElse(true);
  }

  private synchronized void replace(Connection next) {
    // The old client is not closed: a deal may still be using it, and its idle resources are released by themselves.
    connection = next;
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

  private String ask(String systemPrompt, String userPrompt, long maxTokens) {
    Connection current = connection;
    if (current == null) {
      throw new UnprocessableEntityException("The AI is not connected. Check it in the Integrations screen");
    }
    MessageCreateParams params = MessageCreateParams.builder()
        .model(current.model())
        .maxTokens(maxTokens)
        .system(systemPrompt)
        .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.LOW).build())
        .addUserMessage(userPrompt)
        .build();

    Message response;
    try {
      response = current.client().messages().create(params);
    } catch (UnauthorizedException e) {
      throw new UnprocessableEntityException("Anthropic no longer accepts the AI key. Replace it in the Integrations screen");
    }
    return response.content().stream()
        .flatMap(block -> block.text().stream())
        .map(text -> text.text())
        .reduce("", String::concat)
        .trim();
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
