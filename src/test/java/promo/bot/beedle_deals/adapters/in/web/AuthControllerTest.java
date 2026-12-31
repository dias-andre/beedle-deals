package promo.bot.beedle_deals.adapters.in.web;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.InvalidSetupCodeException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, properties = { "spring.profiles.active=test" })
@Import(SecurityConfig.class)
public class AuthControllerTest {

  private static final UUID USER_ID = UUID.randomUUID();

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private AdminAuthUseCases auth;

  @MockitoBean
  private ApiKeyUseCases apiKeys;

  private MockHttpServletRequestBuilder passwordRequest(String route, String password) {
    return post("/api/v1/auth/" + route)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(Map.of("code", "setup-code", "username", "andre", "password", password)));
  }

  private MockHttpSession login(MockHttpSession session) throws Exception {
    AdminUser user = mock(AdminUser.class);
    when(user.getId()).thenReturn(USER_ID);
    when(user.getUsername()).thenReturn("andre");
    when(auth.authenticate("andre", "correct-password")).thenReturn(Optional.of(user));
    when(auth.isSessionValid(USER_ID, 0)).thenReturn(true);
    return (MockHttpSession) mockMvc.perform(passwordRequest("login", "correct-password").session(session).with(csrf()))
        .andExpect(status().isNoContent())
        .andReturn().getRequest().getSession(false);
  }

  @Test
  void shouldReturn201WhenAdminIsCreated() throws Exception {
    mockMvc.perform(passwordRequest("setup", "correct-password").with(csrf()))
        .andExpect(status().isCreated());
  }

  @Test
  void shouldReturn409WhenAdminAlreadyExists() throws Exception {
    doThrow(new AlreadyExistsException("configured")).when(auth).setup("setup-code", "andre", "correct-password");

    mockMvc.perform(passwordRequest("setup", "correct-password").with(csrf()))
        .andExpect(status().isConflict());
  }

  @Test
  void shouldReturn401WhenSetupCodeIsWrong() throws Exception {
    doThrow(new InvalidSetupCodeException()).when(auth).setup("setup-code", "andre", "correct-password");

    mockMvc.perform(passwordRequest("setup", "correct-password").with(csrf()))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("INVALID_SETUP_CODE"));
  }

  @Test
  void shouldReturn400WhenSetupPasswordIsTooShort() throws Exception {
    mockMvc.perform(passwordRequest("setup", "short").with(csrf()))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldRenewSessionIdOnLogin() throws Exception {
    var anonymous = new MockHttpSession();
    String previousId = anonymous.getId();

    MockHttpSession session = login(anonymous);

    assertNotEquals(previousId, session.getId());
    mockMvc.perform(get("/api/v1/auth/me").session(session))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("andre"))
        .andExpect(jsonPath("$.id").value(USER_ID.toString()));
  }

  @Test
  void shouldReturn401WhenPasswordIsWrong() throws Exception {
    mockMvc.perform(passwordRequest("login", "wrong-password").with(csrf()))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
  }

  @Test
  void shouldReturn403WhenLoginHasNoCsrfToken() throws Exception {
    mockMvc.perform(passwordRequest("login", "correct-password"))
        .andExpect(status().isForbidden());
  }

  // A fresh context: csrf() in other tests swaps the token repository of the cached one.
  @Test
  @DirtiesContext(methodMode = DirtiesContext.MethodMode.BEFORE_METHOD)
  void shouldReturn401AndSendCsrfCookieWhenNotLoggedIn() throws Exception {
    mockMvc.perform(get("/api/v1/auth/me"))
        .andExpect(status().isUnauthorized())
        .andExpect(cookie().exists("XSRF-TOKEN"));
  }

  private MockHttpServletRequestBuilder changePassword(MockHttpSession session) {
    return put("/api/v1/auth/password").session(session).with(csrf())
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"currentPassword\": \"correct-password\", \"newPassword\": \"another-password\"}");
  }

  @Test
  void shouldKeepOnlyCurrentSessionAfterPasswordChange() throws Exception {
    MockHttpSession current = login(new MockHttpSession());
    MockHttpSession other = login(new MockHttpSession());
    AdminUser changed = mock(AdminUser.class);
    when(changed.getId()).thenReturn(USER_ID);
    when(changed.getUsername()).thenReturn("andre");
    when(changed.getSessionVersion()).thenReturn(1);
    when(auth.changePassword(USER_ID, "correct-password", "another-password")).thenReturn(changed);

    mockMvc.perform(changePassword(current)).andExpect(status().isNoContent());
    when(auth.isSessionValid(USER_ID, 0)).thenReturn(false);
    when(auth.isSessionValid(USER_ID, 1)).thenReturn(true);

    mockMvc.perform(get("/api/v1/auth/me").session(current)).andExpect(status().isOk());
    mockMvc.perform(get("/api/v1/auth/me").session(other)).andExpect(status().isUnauthorized());
    assertTrue(other.isInvalid());
  }

  @Test
  void shouldReturn422WhenCurrentPasswordIsWrong() throws Exception {
    MockHttpSession session = login(new MockHttpSession());
    when(auth.changePassword(USER_ID, "correct-password", "another-password"))
        .thenThrow(new UnprocessableEntityException("wrong"));

    mockMvc.perform(changePassword(session)).andExpect(status().isUnprocessableContent());
  }

  @Test
  void shouldInvalidateSessionOnLogout() throws Exception {
    MockHttpSession session = login(new MockHttpSession());

    mockMvc.perform(post("/api/v1/auth/logout").session(session).with(csrf()))
        .andExpect(status().isNoContent());

    assertTrue(session.isInvalid());
  }

  @Test
  void shouldReturn401WhenLoggingOutWithoutSession() throws Exception {
    mockMvc.perform(post("/api/v1/auth/logout").with(csrf()))
        .andExpect(status().isUnauthorized());
  }
}
