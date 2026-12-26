package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public class GroupApplication implements GroupUseCases {
    private final GroupRepositoryPort repository;

    public GroupApplication(GroupRepositoryPort repo) {
        this.repository = repo;
    }

    @Override
    @Transactional
    public GroupModel createGroup(String name, String externalId) {
        GroupModel newgp = new GroupModel(name, externalId, OffsetDateTime.now());
        this.repository.saveGroup(newgp);
        return newgp;
    }

    @Override
    @Transactional
    public boolean deleteGroup(String externalId) {
        return this.repository.deleteGroup(externalId);
    }

    @Override
    @Transactional
    public Optional<GroupModel> getGroup(String externalId) {
        return this.repository.getGroupByExternalId(externalId);
    }

    @Override
    @Transactional
    public List<GroupModel> listGroups() {
        return this.repository.listGroups();
    }
}
