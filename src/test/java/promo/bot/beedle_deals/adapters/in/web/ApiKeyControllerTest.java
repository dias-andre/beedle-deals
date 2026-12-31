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
import promo.bot.beedle_deals.core.domain.NewApiKey;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static promo.bot.beedle_deals.adapters.in.web.AdminSessions.admin;

@WebMvcTest(controllers = ApiKeyController.class, properties = { "spring.profiles.active=test" })
@Import(SecurityConfig.class)
public class ApiKeyControllerTest {

  private final ApiKey apiKey = new ApiKey("scraper", "secret-hash", "bdl_123456", OffsetDateTime.now());

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ApiKeyUseCases apiKeys;

  // Required by SecurityConfig.
  @MockitoBean
  private AdminAuthUseCases auth;

  @BeforeEach
  void setUp() {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(true);
  }

  private MockHttpServletRequestBuilder create(String name) {
    return post("/api/v1/api-keys").contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\": \"%s\"}".formatted(name));
  }

  @Test
  void shouldShowTheKeyOnlyWhenCreated() throws Exception {
    when(apiKeys.create("scraper")).thenReturn(new NewApiKey(apiKey, "bdl_123456789"));
    when(apiKeys.list()).thenReturn(List.of(apiKey));

    mockMvc.perform(create("scraper").with(admin()).with(csrf()))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.key").value("bdl_123456789"))
        .andExpect(jsonPath("$.apiKey.name").value("scraper"));
    mockMvc.perform(get("/api/v1/api-keys").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].prefix").value("bdl_123456"))
        .andExpect(jsonPath("$[0].key").doesNotExist())
        .andExpect(jsonPath("$[0].keyHash").doesNotExist());
  }

  @Test
  void shouldReturn400WhenNameIsBlankOrTooLong() throws Exception {
    mockMvc.perform(create(" ").with(admin()).with(csrf())).andExpect(status().isBadRequest());
    mockMvc.perform(create("a".repeat(51)).with(admin()).with(csrf())).andExpect(status().isBadRequest());
  }

  @Test
  void shouldRevokeKey() throws Exception {
    UUID unknown = UUID.randomUUID();
    doThrow(new NotFoundException("unknown")).when(apiKeys).revoke(unknown);

    mockMvc.perform(delete("/api/v1/api-keys/" + UUID.randomUUID()).with(admin()).with(csrf()))
        .andExpect(status().isNoContent());
    mockMvc.perform(delete("/api/v1/api-keys/" + unknown).with(admin()).with(csrf()))
        .andExpect(status().isNotFound());
  }

  @Test
  void shouldRequireSessionOutsideProd() throws Exception {
    mockMvc.perform(get("/api/v1/api-keys")).andExpect(status().isUnauthorized());
    mockMvc.perform(create("scraper")).andExpect(status().isUnauthorized());
  }
}
