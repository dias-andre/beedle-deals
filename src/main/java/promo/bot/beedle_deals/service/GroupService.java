package promo.bot.beedle_deals.service;

import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.model.Bot;
import promo.bot.beedle_deals.model.Channel;
import promo.bot.beedle_deals.model.GroupModel;
import promo.bot.beedle_deals.repository.BotRepository;
import promo.bot.beedle_deals.repository.GroupRepository;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GroupService {
  private final GroupRepository repository;
  private final BotRepository bots;

  public GroupService(GroupRepository repository, BotRepository bots) {
    this.repository = repository;
    this.bots = bots;
  }
  /** @throws promo.bot.beedle_deals.exception.AlreadyExistsException when the bot already has this channel */
  @Transactional
  public GroupModel createGroup(UUID botId, String name, String externalId) {
    if (repository.find(botId, externalId).isPresent()) {
      throw new AlreadyExistsException("This channel is already registered");
    }
    return repository.saveGroup(new GroupModel(botId, name, externalId, OffsetDateTime.now()));
  }
  @Transactional
  public boolean deleteGroup(UUID id) {
    return repository.deleteGroup(id);
  }
  @Transactional
  public List<Channel> listChannels() {
    Map<UUID, Bot> byId = bots.list().stream().collect(Collectors.toMap(Bot::getId, Function.identity()));
    return repository.listGroups().stream()
        .map(group -> new Channel(group, byId.get(group.getBotId())))
        .toList();
  }
}
