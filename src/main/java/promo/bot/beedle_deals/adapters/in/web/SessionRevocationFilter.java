package promo.bot.beedle_deals.adapters.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;

import java.io.IOException;

/**
 * Drops sessions whose user was removed or changed the password since the login.
 * Not a Spring bean on purpose: it must run only inside the security filter chain.
 */
public class SessionRevocationFilter extends OncePerRequestFilter {
    private final AdminAuthUseCases auth;

    public SessionRevocationFilter(AdminAuthUseCases auth) {
        this.auth = auth;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().substring(request.getContextPath().length()).startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !isValid(authentication)) {
            SecurityContextHolder.clearContext();
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isValid(Authentication authentication) {
        return authentication.getPrincipal() instanceof AdminPrincipal principal
                && auth.isSessionValid(principal.id(), principal.sessionVersion());
    }
}
