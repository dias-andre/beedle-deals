package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.AdminUser;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdminUserRepositoryPort {
    AdminUser save(AdminUser admin);
    Optional<AdminUser> findById(UUID id);
    Optional<AdminUser> findByUsername(String username);
    List<AdminUser> findAll();
    /** Same as {@link #findAll()}, but keeps the users locked until the transaction ends. */
    List<AdminUser> findAllForUpdate();
    void delete(AdminUser admin);
}
