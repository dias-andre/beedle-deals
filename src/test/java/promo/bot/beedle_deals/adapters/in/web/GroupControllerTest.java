package promo.bot.beedle_deals.adapters.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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

  @Test
  void shouldListChannels() throws Exception {
    when(groups.listGroups()).thenReturn(List.of(new GroupModel("deals", "123", OffsetDateTime.now())));

    mockMvc.perform(get("/api/v1/groups").header("X-API-KEY", "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].externalId").value("123"))
        .andExpect(jsonPath("$[0].name").value("deals"));
  }

  @Test
  void shouldDeleteChannel() throws Exception {
    when(groups.deleteGroup("123")).thenReturn(true);

    mockMvc.perform(delete("/api/v1/groups/123").header("X-API-KEY", "test-key"))
        .andExpect(status().isNoContent());
    mockMvc.perform(delete("/api/v1/groups/unknown").header("X-API-KEY", "test-key"))
        .andExpect(status().isNotFound());
  }

  @Test
  void shouldRequireAuthentication() throws Exception {
    mockMvc.perform(get("/api/v1/groups")).andExpect(status().isUnauthorized());
  }
}
