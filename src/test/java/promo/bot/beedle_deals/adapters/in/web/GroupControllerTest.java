package promo.bot.beedle_deals.adapters.in.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static promo.bot.beedle_deals.adapters.in.web.AdminSessions.admin;

@WebMvcTest(controllers = GroupController.class,
    properties = { "spring.profiles.active=prod", "MASTER_API_KEY=test-key" })
@Import(SecurityConfig.class)
public class GroupControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private GroupUseCases groups;

  // Required by SecurityConfig.
  @MockitoBean
  private AdminAuthUseCases auth;

  @MockitoBean
  private ApiKeyUseCases apiKeys;

  @BeforeEach
  void setUp() {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(true);
  }

  @Test
  void shouldListChannels() throws Exception {
    when(groups.listGroups()).thenReturn(List.of(new GroupModel("deals", "123", OffsetDateTime.now())));

    mockMvc.perform(get("/api/v1/groups").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].externalId").value("123"))
        .andExpect(jsonPath("$[0].name").value("deals"));
  }

  @Test
  void shouldDeleteChannel() throws Exception {
    when(groups.deleteGroup("123")).thenReturn(true);

    mockMvc.perform(delete("/api/v1/groups/123").with(admin()).with(csrf()))
        .andExpect(status().isNoContent());
    mockMvc.perform(delete("/api/v1/groups/unknown").with(admin()).with(csrf()))
        .andExpect(status().isNotFound());
  }

  @Test
  void shouldRequireAuthentication() throws Exception {
    mockMvc.perform(get("/api/v1/groups")).andExpect(status().isUnauthorized());
  }
}
