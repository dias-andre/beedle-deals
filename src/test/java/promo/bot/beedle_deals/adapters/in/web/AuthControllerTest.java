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
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;
import promo.bot.beedle_deals.infra.config.SecurityConfig;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, properties = { "spring.profiles.active=test" })
@Import(SecurityConfig.class)
public class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private AdminAuthUseCases auth;

  private MockHttpServletRequestBuilder passwordRequest(String route, String password) {
    return post("/api/v1/auth/" + route)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(Map.of("password", password)));
  }

  private MockHttpSession login(MockHttpSession session) throws Exception {
    when(auth.verifyPassword("correct-password")).thenReturn(true);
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
    doThrow(new AlreadyExistsException("configured")).when(auth).setup("correct-password");

    mockMvc.perform(passwordRequest("setup", "correct-password").with(csrf()))
        .andExpect(status().isConflict());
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
        .andExpect(jsonPath("$.username").value("admin"));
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
