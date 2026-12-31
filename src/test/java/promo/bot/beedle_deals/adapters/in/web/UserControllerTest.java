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
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.ConflictException;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static promo.bot.beedle_deals.adapters.in.web.AdminSessions.admin;

@WebMvcTest(controllers = UserController.class, properties = { "spring.profiles.active=test" })
@Import(SecurityConfig.class)
public class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AdminAuthUseCases auth;

  @MockitoBean
  private ApiKeyUseCases apiKeys;

  @BeforeEach
  void setUp() {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(true);
  }

  private MockHttpServletRequestBuilder create(String username, String password) {
    return post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\": \"%s\", \"password\": \"%s\"}".formatted(username, password))
        .with(admin()).with(csrf());
  }

  @Test
  void shouldListUsersWithoutPasswordHash() throws Exception {
    when(auth.listUsers()).thenReturn(List.of(new AdminUser("andre", "secret-hash", OffsetDateTime.now())));

    mockMvc.perform(get("/api/v1/users").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].username").value("andre"))
        .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
  }

  @Test
  void shouldCreateUser() throws Exception {
    when(auth.createUser("maria", "correct-password"))
        .thenReturn(new AdminUser("maria", "hash", OffsetDateTime.now()));

    mockMvc.perform(create("maria", "correct-password"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.username").value("maria"));
  }

  @Test
  void shouldReturn400WhenNewUserIsInvalid() throws Exception {
    mockMvc.perform(create("maria", "short")).andExpect(status().isBadRequest());
    mockMvc.perform(create("maria silva", "correct-password")).andExpect(status().isBadRequest());
    mockMvc.perform(create("", "correct-password")).andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn409WhenUsernameIsTaken() throws Exception {
    when(auth.createUser(any(), any())).thenThrow(new AlreadyExistsException("taken"));

    mockMvc.perform(create("maria", "correct-password")).andExpect(status().isConflict());
  }

  @Test
  void shouldDeleteUser() throws Exception {
    UUID id = UUID.randomUUID();

    mockMvc.perform(delete("/api/v1/users/" + id).with(admin()).with(csrf()))
        .andExpect(status().isNoContent());

    verify(auth).deleteUser(id);
  }

  @Test
  void shouldMapDeleteErrors() throws Exception {
    UUID last = UUID.randomUUID();
    UUID unknown = UUID.randomUUID();
    doThrow(new ConflictException("last user")).when(auth).deleteUser(last);
    doThrow(new NotFoundException("unknown")).when(auth).deleteUser(unknown);

    mockMvc.perform(delete("/api/v1/users/" + last).with(admin()).with(csrf())).andExpect(status().isConflict());
    mockMvc.perform(delete("/api/v1/users/" + unknown).with(admin()).with(csrf())).andExpect(status().isNotFound());
    mockMvc.perform(delete("/api/v1/users/not-a-uuid").with(admin()).with(csrf())).andExpect(status().isBadRequest());
  }

  @Test
  void shouldRequireSessionEvenOutsideProd() throws Exception {
    mockMvc.perform(get("/api/v1/users")).andExpect(status().isUnauthorized());
  }
}
