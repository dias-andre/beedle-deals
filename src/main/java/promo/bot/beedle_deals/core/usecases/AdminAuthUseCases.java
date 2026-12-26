package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.AdminUser;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdminAuthUseCases {
    /** The code that {@link #setup} requires. Empty once any user exists. */
    Optional<String> pendingSetupCode();
    /** Creates the first user. Refused once any user exists. */
    void setup(String code, String username, String password);
    Optional<AdminUser> authenticate(String username, String password);
    boolean isSessionValid(UUID userId, int sessionVersion);
    /** Revokes every session of the user; the returned user carries the new session version. */
    AdminUser changePassword(UUID userId, String currentPassword, String newPassword);
    List<AdminUser> listUsers();
    AdminUser createUser(String username, String password);
    /** Refused when it is the last user. */
    void deleteUser(UUID userId);
}
