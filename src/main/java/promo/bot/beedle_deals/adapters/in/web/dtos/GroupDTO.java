package promo.bot.beedle_deals.adapters.in.web.dtos;

import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.domain.Channel;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GroupDTO(UUID id, String externalId, String name, UUID botId, String botName, BotPlatform platform,
    OffsetDateTime registeredAt) {
  public static GroupDTO from(Channel channel) {
    var group = channel.group();
    var bot = channel.bot();
    return new GroupDTO(group.getId(), group.getExternalId(), group.getName(), bot.getId(), bot.getName(),
        bot.getPlatform(), group.getRegisteredAt());
  }
}
