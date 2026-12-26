package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.GroupModel;

import java.util.List;
import java.util.Optional;

public interface GroupUseCases {
    GroupModel createGroup(String name, String externalId);
    boolean deleteGroup(String externalId);
    Optional<GroupModel> getGroup(String externalId);
    List<GroupModel> listGroups();
}
