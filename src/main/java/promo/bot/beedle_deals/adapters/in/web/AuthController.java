package promo.bot.beedle_deals.adapters.in.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import promo.bot.beedle_deals.adapters.in.web.dtos.ErrorDTO;
import promo.bot.beedle_deals.adapters.in.web.dtos.LoginDTO;
import promo.bot.beedle_deals.adapters.in.web.dtos.SetupDTO;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;

import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final String ADMIN = "admin";

    private final AdminAuthUseCases auth;
    private final SecurityContextRepository contextRepository;
    private final SessionAuthenticationStrategy sessionStrategy;
    private final LogoutHandler logoutHandler;

    public AuthController(AdminAuthUseCases auth, SecurityContextRepository contextRepository,
            SessionAuthenticationStrategy sessionStrategy, LogoutHandler logoutHandler) {
        this.auth = auth;
        this.contextRepository = contextRepository;
        this.sessionStrategy = sessionStrategy;
        this.logoutHandler = logoutHandler;
    }

    @PostMapping("/setup")
    public ResponseEntity<Void> setup(@Valid @RequestBody SetupDTO dto) {
        auth.setup(dto.password());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request,
            HttpServletResponse response) {
        if (!auth.verifyPassword(dto.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorDTO("INVALID_CREDENTIALS", "Invalid password", OffsetDateTime.now()));
        }

        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                ADMIN, null, AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        // Renews the session id and the CSRF token before the session gains privileges.
        sessionStrategy.onAuthentication(authentication, request, response);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication authentication, HttpServletRequest request,
            HttpServletResponse response) {
        logoutHandler.logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public Map<String, String> me(Authentication authentication) {
        return Map.of("username", authentication.getName());
    }
}
