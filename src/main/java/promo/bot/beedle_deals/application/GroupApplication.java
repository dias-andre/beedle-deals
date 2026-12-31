package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.Bot;
import promo.bot.beedle_deals.core.domain.Channel;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.ports.BotRepositoryPort;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GroupApplication implements GroupUseCases {
  private final GroupRepositoryPort repository;
  private final BotRepositoryPort bots;

  public GroupApplication(GroupRepositoryPort repository, BotRepositoryPort bots) {
    this.repository = repository;
    this.bots = bots;
  }

  @Override
  @Transactional
  public GroupModel createGroup(UUID botId, String name, String externalId) {
    if (repository.find(botId, externalId).isPresent()) {
      throw new AlreadyExistsException("This channel is already registered");
    }
    return repository.saveGroup(new GroupModel(botId, name, externalId, OffsetDateTime.now()));
  }

  @Override
  @Transactional
  public boolean deleteGroup(UUID id) {
    return repository.deleteGroup(id);
  }

  @Override
  @Transactional
  public List<Channel> listChannels() {
    Map<UUID, Bot> byId = bots.list().stream().collect(Collectors.toMap(Bot::getId, Function.identity()));
    return repository.listGroups().stream()
        .map(group -> new Channel(group, byId.get(group.getBotId())))
        .toList();
  }
}
