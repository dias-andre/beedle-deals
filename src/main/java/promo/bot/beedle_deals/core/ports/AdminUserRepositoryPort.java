package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.AdminUser;

import java.util.Optional;

public interface AdminUserRepositoryPort {
    AdminUser save(AdminUser admin);
    Optional<AdminUser> find();
}
