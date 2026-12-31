package promo.bot.beedle_deals.config;

import promo.bot.beedle_deals.controller.UserController;
import promo.bot.beedle_deals.service.AdminAuthService;
import promo.bot.beedle_deals.service.ApiKeyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Uses the panel files of src/test/resources/static. */
@WebMvcTest(controllers = UserController.class, properties = { "spring.profiles.active=test" })
@Import({ SecurityConfig.class, WebConfig.class })
public class WebConfigTest {

  @Autowired
  private MockMvc mockMvc;

  // Required by SecurityConfig.
  @MockitoBean
  private AdminAuthService auth;

  @MockitoBean
  private ApiKeyService apiKeys;

  @ParameterizedTest
  @ValueSource(strings = { "/index.html", "/login", "/send-deal", "/users/123" })
  void shouldServePanelWithoutCachingIt(String route) throws Exception {
    mockMvc.perform(get(route))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Test panel")))
        .andExpect(header().string("Cache-Control", "no-cache"));
  }

  @Test
  void shouldServePanelOnRoot() throws Exception {
    mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
  }

  @Test
  void shouldCacheAssets() throws Exception {
    mockMvc.perform(get("/assets/app-hash.js"))
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "max-age=31536000, public, immutable"));
  }

  @ParameterizedTest
  @ValueSource(strings = { "/assets/missing.js", "/missing.png" })
  void shouldReturn404InsteadOfPanel(String route) throws Exception {
    mockMvc.perform(get(route)).andExpect(status().isNotFound());
  }

  @Test
  void shouldNotServePanelOnUnknownApiRoute() throws Exception {
    mockMvc.perform(get("/api/v1/unknown")).andExpect(status().isUnauthorized());
  }
}
