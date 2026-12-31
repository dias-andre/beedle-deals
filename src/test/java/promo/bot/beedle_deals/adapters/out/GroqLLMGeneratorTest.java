package promo.bot.beedle_deals.adapters.out;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class GroqLLMGeneratorTest {
  private static final IntegrationSettings SETTINGS = new IntegrationSettings("key", "openai/gpt-oss-120b");

  private HttpServer server;
  private GroqLLMGenerator generator;
  private volatile int status = 200;
  private volatile String body = "{}";
  private volatile String request = "";

  @BeforeEach
  void setUp() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      request = exchange.getRequestURI().getPath() + " " + exchange.getRequestHeaders().getFirst("Authorization")
          + " " + new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
      byte[] response = body.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(status, response.length);
      exchange.getResponseBody().write(response);
      exchange.close();
    });
    server.start();
    generator = new GroqLLMGenerator("http://127.0.0.1:" + server.getAddress().getPort());
  }

  @AfterEach
  void tearDown() {
    server.stop(0);
  }

  @Test
  void shouldCheckTheKeyAndTheModel() {
    generator.connect(SETTINGS);

    assertEquals("/models/openai/gpt-oss-120b Bearer key ", request);
  }

  @Test
  void shouldTurnTheAnswerIntoASlug() {
    generator.connect(SETTINGS);
    body = """
        {"choices":[{"message":{"content":"Echo Dot 5"}}]}""";

    assertEquals("echo-dot-5", generator.generateCanonicalSlug("Echo Dot 5 em promoção"));
    assertTrue(request.startsWith("/chat/completions"));
  }

  @Test
  void shouldRefuseBadKeyUnknownModelAndUnsupportedModel() {
    status = 401;
    assertThrows(UnprocessableEntityException.class, () -> generator.connect(SETTINGS));
    status = 404;
    assertThrows(UnprocessableEntityException.class, () -> generator.connect(SETTINGS));
    assertThrows(UnprocessableEntityException.class,
        () -> generator.connect(new IntegrationSettings("key", "whisper-large-v3")));
  }

  @Test
  void shouldReportTheUsageLimit() {
    generator.connect(SETTINGS);
    status = 429;

    var error = assertThrows(IntegrationUnavailableException.class, () -> generator.generateCanonicalSlug("Echo Dot"));
    assertTrue(error.getMessage().contains("limit"));
  }
}
