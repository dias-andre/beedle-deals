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
import promo.bot.beedle_deals.core.domain.AiModel;
import promo.bot.beedle_deals.core.domain.IntegrationStatus;
import promo.bot.beedle_deals.core.domain.IntegrationStatus.Source;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static promo.bot.beedle_deals.adapters.in.web.AdminSessions.admin;
import static promo.bot.beedle_deals.core.domain.IntegrationProvider.ANTHROPIC;
import static promo.bot.beedle_deals.core.domain.IntegrationProvider.DISCORD;

@WebMvcTest(controllers = IntegrationController.class, properties = { "spring.profiles.active=test" })
@Import(SecurityConfig.class)
public class IntegrationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private IntegrationUseCases integrations;

  // Required by SecurityConfig.
  @MockitoBean
  private AdminAuthUseCases auth;

  @MockitoBean
  private ApiKeyUseCases apiKeys;

  @BeforeEach
  void setUp() {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(true);
  }

  private MockHttpServletRequestBuilder update(String provider) {
    return put("/api/v1/integrations/" + provider).contentType(MediaType.APPLICATION_JSON)
        .content("{\"token\": \"some-token\"}");
  }

  @Test
  void shouldNeverReturnTheToken() throws Exception {
    var status = new IntegrationStatus(DISCORD, Source.PANEL, "oken", null, null, true, null);
    when(integrations.update(DISCORD, "some-token", null)).thenReturn(status);
    when(integrations.list()).thenReturn(List.of(status));

    mockMvc.perform(update("DISCORD").with(admin()).with(csrf()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.lastFour").value("oken"))
        .andExpect(jsonPath("$.token").doesNotExist());
    mockMvc.perform(get("/api/v1/integrations").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].provider").value("DISCORD"))
        .andExpect(jsonPath("$[0].source").value("PANEL"));
  }

  @Test
  void shouldExplainWhyTheTokenWasNotSaved() throws Exception {
    when(integrations.update(DISCORD, "some-token", null)).thenThrow(new UnprocessableEntityException("refused"));
    when(integrations.update(ANTHROPIC, "some-token", null))
        .thenThrow(new IntegrationUnavailableException("offline"));

    mockMvc.perform(update("DISCORD").with(admin()).with(csrf())).andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.message").value("refused"));
    mockMvc.perform(update("ANTHROPIC").with(admin()).with(csrf())).andExpect(status().isServiceUnavailable());
    mockMvc.perform(update("UNKNOWN").with(admin()).with(csrf())).andExpect(status().isBadRequest());
  }

  @Test
  void shouldRemoveAndListModels() throws Exception {
    when(integrations.models(ANTHROPIC)).thenReturn(List.of(new AiModel("some-model", "Some Model")));

    mockMvc.perform(delete("/api/v1/integrations/DISCORD").with(admin()).with(csrf())).andExpect(status().isOk());
    mockMvc.perform(get("/api/v1/integrations/ANTHROPIC/models").with(admin()))
        .andExpect(jsonPath("$[0].id").value("some-model"));
  }

  @Test
  void shouldRequireSession() throws Exception {
    mockMvc.perform(get("/api/v1/integrations")).andExpect(status().isUnauthorized());
    mockMvc.perform(update("DISCORD")).andExpect(status().isUnauthorized());
    mockMvc.perform(update("DISCORD").with(admin())).andExpect(status().isForbidden());
  }
}
