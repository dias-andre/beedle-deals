package promo.bot.beedle_deals.adapters.out;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import promo.bot.beedle_deals.core.domain.AiModel;
import promo.bot.beedle_deals.core.domain.GeneratedCopy;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.IntegrationPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Outbound adapter that implements {@link LLMGeneratorPort} using the OpenAI compatible API of Groq. */
@Slf4j
@Service
public class GroqLLMGenerator implements LLMGeneratorPort, IntegrationPort {
  private static final String BASE_URL = "https://api.groq.com/openai/v1";
  // The thinking of the model counts too.
  private static final int SLUG_MAX_TOKENS = 1024;
  private static final int COPY_MAX_TOKENS = 2048;

  private static final Map<String, Object> COPY_FORMAT = Map.of(
      "type", "json_schema",
      "json_schema", Map.of(
          "name", "sales_copy",
          "strict", true,
          "schema", Map.of(
              "type", "object",
              "properties", Map.of("title", Map.of("type", "string"), "description", Map.of("type", "string")),
              "required", List.of("title", "description"),
              "additionalProperties", false)));

  private record Connection(RestClient client, String model) {
  }

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final String baseUrl;
  private volatile Connection connection;

  @Autowired
  public GroqLLMGenerator() {
    this(BASE_URL);
  }

  GroqLLMGenerator(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  @Override
  public IntegrationProvider provider() {
    return IntegrationProvider.GROQ;
  }

  @Override
  public void connect(IntegrationSettings settings) {
    RestClient client = client(settings.token());
    if (!isSupported(settings.model())) {
      throw new UnprocessableEntityException("Beedle cannot use the model %s. Choose another one"
          .formatted(settings.model()));
    }
    try {
      // Free of charge, and checks the key and the model at once. The model has a slash, so it is not a variable.
      client.get().uri("/models/" + settings.model()).retrieve().toBodilessEntity();
    } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
      throw new UnprocessableEntityException("Groq refused this key. Copy it again or create another one");
    } catch (HttpClientErrorException.NotFound e) {
      throw new UnprocessableEntityException("The model %s is not available for this key. Choose another one"
          .formatted(settings.model()));
    } catch (RestClientException e) {
      log.warn("Could not check the Groq key", e);
      throw new IntegrationUnavailableException("Could not reach Groq. Try again in a moment");
    }
    connection = new Connection(client, settings.model());
  }

  @Override
  public void disconnect() {
    connection = null;
  }

  @Override
  public List<AiModel> models() {
    Connection current = connection;
    if (current == null) {
      return List.of();
    }
    try {
      List<AiModel> models = new ArrayList<>();
      for (JsonNode model : read(current.client().get().uri("/models").retrieve().body(String.class)).path("data")) {
        String id = model.path("id").asText();
        if (isSupported(id)) {
          models.add(new AiModel(id, id));
        }
      }
      return models;
    } catch (RestClientException e) {
      log.warn("Could not list the Groq models", e);
      throw new IntegrationUnavailableException("Could not list the models of Groq. Try again in a moment");
    }
  }

  // The request uses parameters that only the GPT-OSS models are known to accept. Safeguard is a classifier.
  private static boolean isSupported(String model) {
    return model.startsWith("openai/gpt-oss-") && !model.contains("safeguard");
  }

  @Override
  public String generateCanonicalSlug(String rawTitle) {
    String answer = ask(LlmTexts.SLUG_SYSTEM_PROMPT, LlmTexts.slugPrompt(rawTitle), SLUG_MAX_TOKENS, null);
    return LlmTexts.toSlug(answer, rawTitle);
  }

  @Override
  public GeneratedCopy generateSalesCopy(ProductModel product, String categoryPrompt) {
    String prompt = LlmTexts.copyPrompt(product, categoryPrompt);
    return LlmTexts.toCopy(ask(LlmTexts.COPY_SYSTEM_PROMPT, prompt, COPY_MAX_TOKENS, COPY_FORMAT));
  }

  private String ask(String systemPrompt, String userPrompt, int maxTokens, Map<String, Object> format) {
    Connection current = connection;
    if (current == null) {
      throw new UnprocessableEntityException("The AI is not connected. Check it in the Integrations screen");
    }
    var request = new java.util.LinkedHashMap<String, Object>();
    request.put("model", current.model());
    request.put("max_completion_tokens", maxTokens);
    request.put("reasoning_effort", "low");
    request.put("include_reasoning", false);
    request.put("messages", List.of(
        Map.of("role", "system", "content", systemPrompt),
        Map.of("role", "user", "content", userPrompt)));
    if (format != null) {
      request.put("response_format", format);
    }

    try {
      String response = current.client().post().uri("/chat/completions")
          .contentType(MediaType.APPLICATION_JSON)
          .body(request)
          .retrieve()
          .body(String.class);
      return read(response).path("choices").path(0).path("message").path("content").asText("").trim();
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new UnprocessableEntityException("Groq no longer accepts the AI key. Replace it in the Integrations screen");
    } catch (HttpClientErrorException.TooManyRequests e) {
      throw new IntegrationUnavailableException("The usage limit of Groq was reached. Try again later");
    } catch (RestClientException e) {
      log.warn("Groq did not answer", e);
      throw new IntegrationUnavailableException("Groq could not answer. Try again in a moment");
    }
  }

  private JsonNode read(String json) {
    try {
      return objectMapper.readTree(json);
    } catch (Exception e) {
      throw new IntegrationUnavailableException("Groq sent an answer that cannot be read. Try again in a moment");
    }
  }

  private RestClient client(String token) {
    var factory = new JdkClientHttpRequestFactory(
        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
    factory.setReadTimeout(Duration.ofSeconds(60));
    return RestClient.builder()
        .requestFactory(factory)
        .baseUrl(baseUrl)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
        .build();
  }
}
