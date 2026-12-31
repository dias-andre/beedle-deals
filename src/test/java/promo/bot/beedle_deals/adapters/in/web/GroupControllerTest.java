package promo.bot.beedle_deals.adapters.in.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import promo.bot.beedle_deals.core.domain.Bot;
import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.domain.Channel;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static promo.bot.beedle_deals.adapters.in.web.AdminSessions.admin;

@WebMvcTest(controllers = GroupController.class,
    properties = { "spring.profiles.active=prod" })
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
    var bot = new Bot(BotPlatform.DISCORD, "Deals bot");
    when(groups.listChannels())
        .thenReturn(List.of(new Channel(new GroupModel(bot.getId(), "deals", "123", OffsetDateTime.now()), bot)));

    mockMvc.perform(get("/api/v1/groups").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].externalId").value("123"))
        .andExpect(jsonPath("$[0].name").value("deals"))
        .andExpect(jsonPath("$[0].botName").value("Deals bot"));
  }

  @Test
  void shouldDeleteChannel() throws Exception {
    UUID id = UUID.randomUUID();
    when(groups.deleteGroup(id)).thenReturn(true);

    mockMvc.perform(delete("/api/v1/groups/" + id).with(admin()).with(csrf()))
        .andExpect(status().isNoContent());
    mockMvc.perform(delete("/api/v1/groups/" + UUID.randomUUID()).with(admin()).with(csrf()))
        .andExpect(status().isNotFound());
  }

  @Test
  void shouldRequireAuthentication() throws Exception {
    mockMvc.perform(get("/api/v1/groups")).andExpect(status().isUnauthorized());
  }
}
