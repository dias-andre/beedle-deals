package promo.bot.beedle_deals.adapters.in.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import promo.bot.beedle_deals.core.domain.ApiKey;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.LLMStatus;
import promo.bot.beedle_deals.core.domain.SystemStatus;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;
import promo.bot.beedle_deals.core.usecases.ListNotificationsUseCase;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;
import promo.bot.beedle_deals.core.usecases.SystemStatusUseCase;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static promo.bot.beedle_deals.adapters.in.web.AdminSessions.admin;

@WebMvcTest(controllers = { NotificationController.class, AuthController.class, UserController.class, StatusController.class,
    GroupController.class, ApiKeyController.class },
    properties = { "spring.profiles.active=prod", "MASTER_API_KEY=test-key" })
@Import(SecurityConfig.class)
public class ApiAccessRulesTest {

  private static final String API_KEY = "bdl_some-key";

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
  private ListNotificationsUseCase history;

  @MockitoBean
  private AdminAuthUseCases auth;

  @MockitoBean
  private ApiKeyUseCases apiKeys;

  @MockitoBean
  private SystemStatusUseCase systemStatus;

  @MockitoBean
  private GroupUseCases groups;

  @BeforeEach
  void setUp() {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(true);
    when(apiKeys.authenticate(API_KEY))
        .thenReturn(Optional.of(new ApiKey("scraper", "hash", "bdl_123456", OffsetDateTime.now())));
  }

  private MockHttpServletRequestBuilder notification() {
    return post("/api/v1/notifications").contentType(MediaType.APPLICATION_JSON).content(BODY);
  }

  private MockHttpServletRequestBuilder setup() {
    return post("/api/v1/auth/setup").contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\": \"andre\", \"password\": \"correct-password\"}");
  }

  @Test
  void shouldAcceptApiKeyWithoutCsrfToken() throws Exception {
    mockMvc.perform(notification().header("X-API-KEY", API_KEY))
        .andExpect(status().isOk());
    verify(dealUseCase).execute(any(), eq(new DealSender(DealSender.Type.API_KEY, "scraper")));

    mockMvc.perform(get("/api/v1/groups").header("X-API-KEY", API_KEY)).andExpect(status().isOk());
  }

  @Test
  void shouldReturn401WhenApiKeyIsMissingOrWrong() throws Exception {
    mockMvc.perform(notification()).andExpect(status().isUnauthorized());
    mockMvc.perform(notification().header("X-API-KEY", "wrong")).andExpect(status().isUnauthorized());
    mockMvc.perform(notification().header("X-API-KEY", "test-key")).andExpect(status().isUnauthorized());
  }

  @Test
  void shouldAcceptAdminSessionWithCsrfToken() throws Exception {
    mockMvc.perform(notification().with(admin()).with(csrf()))
        .andExpect(status().isOk());
    verify(dealUseCase).execute(any(), eq(new DealSender(DealSender.Type.USER, "andre")));
  }

  @Test
  void shouldReturn403WhenAdminSessionHasNoCsrfToken() throws Exception {
    mockMvc.perform(notification().with(admin()))
        .andExpect(status().isForbidden());
  }

  @Test
  void shouldReturn401WhenSessionWasRevoked() throws Exception {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(false);

    mockMvc.perform(notification().with(admin()).with(csrf())).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/api/v1/users").with(admin())).andExpect(status().isUnauthorized());
  }

  @Test
  void shouldNotAcceptApiKeyOnPanelRoutes() throws Exception {
    for (var request : List.of(get("/api/v1/users"), get("/api/v1/status"), get("/api/v1/notifications"),
        get("/api/v1/auth/me"), get("/api/v1/api-keys"), delete("/api/v1/groups/123"))) {
      mockMvc.perform(request.header("X-API-KEY", API_KEY)).andExpect(status().isForbidden());
    }
    mockMvc.perform(get("/api/v1/users").with(admin())).andExpect(status().isOk());
  }

  @Test
  void shouldShowStatusOnlyToPanelUsers() throws Exception {
    when(systemStatus.get()).thenReturn(new SystemStatus(new BotStatus(true, true, "Beedle", 2),
        new LLMStatus(true, "some-model"), "prod"));

    mockMvc.perform(get("/api/v1/status")).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/api/v1/status").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.discord.name").value("Beedle"))
        .andExpect(jsonPath("$.ai.model").value("some-model"));
  }

  @Test
  void shouldRequireApiKeyAndCsrfTokenOnSetup() throws Exception {
    mockMvc.perform(setup().with(csrf())).andExpect(status().isUnauthorized());
    mockMvc.perform(setup().header("X-API-KEY", "test-key")).andExpect(status().isForbidden());
    mockMvc.perform(setup().header("X-API-KEY", "test-key").with(csrf())).andExpect(status().isCreated());
  }
}
