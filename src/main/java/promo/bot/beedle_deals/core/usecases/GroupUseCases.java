package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.Channel;
import promo.bot.beedle_deals.core.domain.GroupModel;

import java.util.List;
import java.util.UUID;

public interface GroupUseCases {
  /** @throws promo.bot.beedle_deals.core.exceptions.AlreadyExistsException when the bot already has this channel */
  GroupModel createGroup(UUID botId, String name, String externalId);

  boolean deleteGroup(UUID id);

  List<Channel> listChannels();
}
