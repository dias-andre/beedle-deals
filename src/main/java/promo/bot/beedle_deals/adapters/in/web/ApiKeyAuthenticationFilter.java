package promo.bot.beedle_deals.adapters.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;

import java.io.IOException;

/**
 * Authenticates requests that bring a valid {@code X-API-KEY}. The others go on as they came.
 * Not a Spring bean on purpose: it must run only inside the security filter chain.
 */
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {
  public static final String ROLE = "API_KEY";
  private static final String HEADER = "X-API-KEY";

  private final ApiKeyUseCases apiKeys;

  public ApiKeyAuthenticationFilter(ApiKeyUseCases apiKeys) {
    this.apiKeys = apiKeys;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return request.getHeader(HEADER) == null
        || !request.getRequestURI().substring(request.getContextPath().length()).startsWith("/api/");
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    apiKeys.authenticate(request.getHeader(HEADER)).ifPresent(apiKey -> {
      // A new context, so that the one kept in a session is not changed.
      SecurityContext context = SecurityContextHolder.createEmptyContext();
      context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
          new ApiKeyPrincipal(apiKey.getName()), null, AuthorityUtils.createAuthorityList("ROLE_" + ROLE)));
      SecurityContextHolder.setContext(context);
    });
    chain.doFilter(request, response);
  }
}
