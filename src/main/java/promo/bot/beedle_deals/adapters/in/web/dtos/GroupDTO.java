package promo.bot.beedle_deals.adapters.in.web.dtos;

import promo.bot.beedle_deals.core.domain.GroupModel;

import java.time.OffsetDateTime;

public record GroupDTO(String externalId, String name, OffsetDateTime registeredAt) {

    public static GroupDTO from(GroupModel group) {
        return new GroupDTO(group.getExternalId(), group.getName(), group.getRegisteredAt());
    }
}
