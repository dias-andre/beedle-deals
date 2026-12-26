package promo.bot.beedle_deals.adapters.in.web;

import org.springframework.security.core.AuthenticatedPrincipal;
import promo.bot.beedle_deals.core.domain.AdminUser;

import java.io.Serializable;
import java.util.UUID;

/** The logged in user, as kept in the session. */
public record AdminPrincipal(UUID id, String username, int sessionVersion)
        implements AuthenticatedPrincipal, Serializable {

    public static AdminPrincipal of(AdminUser user) {
        return new AdminPrincipal(user.getId(), user.getUsername(), user.getSessionVersion());
    }

    @Override
    public String getName() {
        return username;
    }
}
