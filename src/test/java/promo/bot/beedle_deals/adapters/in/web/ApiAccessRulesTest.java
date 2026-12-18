package promo.bot.beedle_deals.adapters.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = { NotificationController.class, AuthController.class },
    properties = { "spring.profiles.active=prod", "MASTER_API_KEY=test-key" })
@Import(SecurityConfig.class)
public class ApiAccessRulesTest {

  private static final String BODY = """
      {"product": {"name": "Product", "category": "Eletronicos", "affiliateUrl": "https://example.com",
        "imageUrl": "https://example.com/img.jpg", "priceInCents": 1000, "discountPercent": 10},
       "externalGroupId": "channel-123", "platform": "some-platform"}
      """;

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private PostDealUseCase dealUseCase;

  @MockitoBean
  private AdminAuthUseCases auth;

  private MockHttpServletRequestBuilder notification() {
    return post("/api/v1/notifications").contentType(MediaType.APPLICATION_JSON).content(BODY);
  }

  private MockHttpServletRequestBuilder setup() {
    return post("/api/v1/auth/setup").contentType(MediaType.APPLICATION_JSON)
        .content("{\"password\": \"correct-password\"}");
  }

  @Test
  void shouldAcceptApiKeyWithoutCsrfToken() throws Exception {
    mockMvc.perform(notification().header("X-API-KEY", "test-key"))
        .andExpect(status().isOk());
  }

  @Test
  void shouldReturn401WhenApiKeyIsMissingOrWrong() throws Exception {
    mockMvc.perform(notification()).andExpect(status().isUnauthorized());
    mockMvc.perform(notification().header("X-API-KEY", "wrong")).andExpect(status().isUnauthorized());
  }

  @Test
  void shouldAcceptAdminSessionWithCsrfToken() throws Exception {
    mockMvc.perform(notification().with(user("admin").roles("ADMIN")).with(csrf()))
        .andExpect(status().isOk());
  }

  @Test
  void shouldReturn403WhenAdminSessionHasNoCsrfToken() throws Exception {
    mockMvc.perform(notification().with(user("admin").roles("ADMIN")))
        .andExpect(status().isForbidden());
  }

  @Test
  void shouldRequireApiKeyAndCsrfTokenOnSetup() throws Exception {
    mockMvc.perform(setup().with(csrf())).andExpect(status().isUnauthorized());
    mockMvc.perform(setup().header("X-API-KEY", "test-key")).andExpect(status().isForbidden());
    mockMvc.perform(setup().header("X-API-KEY", "test-key").with(csrf())).andExpect(status().isCreated());
  }
}
