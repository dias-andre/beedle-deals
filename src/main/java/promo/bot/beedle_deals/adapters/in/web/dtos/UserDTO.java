package promo.bot.beedle_deals.adapters.in.web.dtos;

import promo.bot.beedle_deals.core.domain.AdminUser;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserDTO(UUID id, String username, OffsetDateTime createdAt) {

    public static UserDTO from(AdminUser user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getCreatedAt());
    }
}
