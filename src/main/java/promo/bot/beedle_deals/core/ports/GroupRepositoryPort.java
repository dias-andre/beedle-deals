package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.Category;
import promo.bot.beedle_deals.core.domain.GroupModel;

import java.util.List;
import java.util.Optional;

public interface GroupRepositoryPort {
    GroupModel saveGroup(GroupModel gp);
    boolean deleteGroup(String externalId);
    Optional<GroupModel> getGroupByExternalId(String externalId);
    List<GroupModel> listGroups();
    List<GroupModel> listGroupsByCategory(Category category);
    void addGroupCategory(Category category, GroupModel group);
    void removeGroupCategory(Category category, GroupModel group);
}
