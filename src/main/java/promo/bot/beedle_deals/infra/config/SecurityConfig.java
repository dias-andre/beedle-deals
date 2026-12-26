package promo.bot.beedle_deals.infra.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import promo.bot.beedle_deals.adapters.in.web.SessionRevocationFilter;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Access rules of the REST API. In {@code prod}, machine clients authenticate with the
 * {@code X-API-KEY} header and the admin panel with a session cookie. Outside {@code prod}
 * no API key is required, so only the session-only routes are protected.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String API_KEY_HEADER = "X-API-KEY";
    private static final String SETUP = "/api/v1/auth/setup";
    private static final String LOGIN = "/api/v1/auth/login";

    private final boolean apiKeyRequired;
    private final byte[] apiKey;

    public SecurityConfig(Environment environment, @Value("${MASTER_API_KEY:}") String apiKey) {
        this.apiKeyRequired = environment.acceptsProfiles(Profiles.of("prod"));
        if (apiKeyRequired && apiKey.isBlank()) {
            throw new IllegalStateException("MASTER_API_KEY is required in the prod profile");
        }
        this.apiKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository contextRepository,
            CsrfTokenRepository csrfTokenRepository, AdminAuthUseCases auth) throws Exception {
        AuthorizationManager<RequestAuthorizationContext> adminOrApiKey = (authentication, context) ->
                new AuthorizationDecision(!apiKeyRequired || hasValidApiKey(context.getRequest())
                        || isAdmin(authentication.get()));
        AuthorizationManager<RequestAuthorizationContext> apiKeyOnly = (authentication, context) ->
                new AuthorizationDecision(!apiKeyRequired || hasValidApiKey(context.getRequest()));

        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, SETUP).access(apiKeyOnly)
                        .requestMatchers(HttpMethod.POST, LOGIN).permitAll()
                        .requestMatchers("/api/v1/auth/**").hasRole("ADMIN")
                        // Session only: an API key must not manage panel users or read the configuration.
                        .requestMatchers("/api/v1/users/**", "/api/v1/status").hasRole("ADMIN")
                        .requestMatchers("/api/**").access(adminOrApiKey)
                        .anyRequest().permitAll())
                .csrf(csrf -> csrf
                        .spa()
                        .csrfTokenRepository(csrfTokenRepository)
                        .ignoringRequestMatchers(this::isMachineRequest))
                // Before the CSRF check, so that a revoked session gets a 401 and not a 403.
                .addFilterBefore(new SessionRevocationFilter(auth), CsrfFilter.class)
                .securityContext(context -> context.securityContextRepository(contextRepository))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, denied) -> {
                            // A client with a bad or missing API key is unauthenticated, not forbidden.
                            boolean unauthenticatedApiCall = denied instanceof CsrfException
                                    && !isAuthRoute(request)
                                    && !isAdmin(SecurityContextHolder.getContext().getAuthentication());
                            response.setStatus(unauthenticatedApiCall
                                    ? HttpStatus.UNAUTHORIZED.value()
                                    : HttpStatus.FORBIDDEN.value());
                        }))
                .logout(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    CsrfTokenRepository csrfTokenRepository() {
        // Readable by JavaScript on purpose: the panel echoes it back in the X-XSRF-TOKEN header.
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> cookie.secure(true).sameSite("Strict"));
        return repository;
    }

    @Bean
    SessionAuthenticationStrategy sessionAuthenticationStrategy(CsrfTokenRepository csrfTokenRepository) {
        return new CompositeSessionAuthenticationStrategy(List.of(
                new ChangeSessionIdAuthenticationStrategy(),
                new CsrfAuthenticationStrategy(csrfTokenRepository)));
    }

    @Bean
    LogoutHandler logoutHandler(CsrfTokenRepository csrfTokenRepository) {
        return new CompositeLogoutHandler(
                new CsrfLogoutHandler(csrfTokenRepository),
                new SecurityContextLogoutHandler());
    }

    // Requests that do not rely on the session cookie, so CSRF does not apply to them.
    private boolean isMachineRequest(HttpServletRequest request) {
        if (isAuthRoute(request) || !path(request).startsWith("/api/")) {
            return false;
        }
        return apiKeyRequired ? hasValidApiKey(request) : request.getSession(false) == null;
    }

    private boolean hasValidApiKey(HttpServletRequest request) {
        String provided = request.getHeader(API_KEY_HEADER);
        return provided != null && MessageDigest.isEqual(apiKey, provided.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean isAuthRoute(HttpServletRequest request) {
        return path(request).startsWith("/api/v1/auth/");
    }

    private static String path(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    private static boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
