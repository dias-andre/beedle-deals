package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.security.AdminPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

/** Requests made by a logged in panel user. */
final class AdminSessions {
  static final AdminPrincipal ADMIN = new AdminPrincipal(UUID.randomUUID(), "andre", 0);

  private AdminSessions() {
  }

  static RequestPostProcessor admin() {
    return authentication(UsernamePasswordAuthenticationToken.authenticated(ADMIN, null,
        AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
  }
}
