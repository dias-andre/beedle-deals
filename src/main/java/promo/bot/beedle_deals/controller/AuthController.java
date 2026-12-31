package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.ChangePasswordDTO;
import promo.bot.beedle_deals.controller.dto.ErrorDTO;
import promo.bot.beedle_deals.controller.dto.LoginDTO;
import promo.bot.beedle_deals.controller.dto.SetupDTO;
import promo.bot.beedle_deals.model.AdminUser;
import promo.bot.beedle_deals.security.AdminPrincipal;
import promo.bot.beedle_deals.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AdminAuthService auth;
    private final SecurityContextRepository contextRepository;
    private final SessionAuthenticationStrategy sessionStrategy;
    private final LogoutHandler logoutHandler;

    public AuthController(AdminAuthService auth, SecurityContextRepository contextRepository,
            SessionAuthenticationStrategy sessionStrategy, LogoutHandler logoutHandler) {
        this.auth = auth;
        this.contextRepository = contextRepository;
        this.sessionStrategy = sessionStrategy;
        this.logoutHandler = logoutHandler;
    }

    @PostMapping("/setup")
    public ResponseEntity<Void> setup(@Valid @RequestBody SetupDTO dto) {
        auth.setup(dto.code().strip(), dto.username(), dto.password());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request,
            HttpServletResponse response) {
        Optional<AdminUser> user = auth.authenticate(dto.username(), dto.password());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorDTO("INVALID_CREDENTIALS", "Invalid username or password", OffsetDateTime.now()));
        }
        startSession(user.get(), request, response);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto,
            @AuthenticationPrincipal AdminPrincipal principal, HttpServletRequest request,
            HttpServletResponse response) {
        AdminUser user = auth.changePassword(principal.id(), dto.currentPassword(), dto.newPassword());
        // Every session was revoked, this one included.
        startSession(user, request, response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication authentication, HttpServletRequest request,
            HttpServletResponse response) {
        logoutHandler.logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal AdminPrincipal principal) {
        return Map.of("id", principal.id(), "username", principal.username());
    }

    private void startSession(AdminUser user, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                AdminPrincipal.of(user), null, AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        // Renews the session id and the CSRF token before the session gains privileges.
        sessionStrategy.onAuthentication(authentication, request, response);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
    }
}
