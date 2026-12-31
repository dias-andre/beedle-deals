package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import promo.bot.beedle_deals.core.domain.Bot;
import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.ports.BotRepositoryPort;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GroupApplicationTest {

  @Mock
  private GroupRepositoryPort repository;

  @Mock
  private BotRepositoryPort bots;

  private GroupApplication application;

  @BeforeEach
  void setUp() {
    application = new GroupApplication(repository, bots);
  }

  @Test
  void shouldRegisterTheChannelOfABot() {
    UUID botId = UUID.randomUUID();
    when(repository.saveGroup(any())).thenAnswer(invocation -> invocation.getArgument(0));

    GroupModel result = application.createGroup(botId, "deals", "123");

    assertEquals(botId, result.getBotId());
    assertEquals("123", result.getExternalId());
  }

  @Test
  void shouldRefuseTheSameChannelTwice() {
    UUID botId = UUID.randomUUID();
    when(repository.find(botId, "123"))
        .thenReturn(Optional.of(new GroupModel(botId, "deals", "123", OffsetDateTime.now())));

    assertThrows(AlreadyExistsException.class, () -> application.createGroup(botId, "deals", "123"));
  }

  @Test
  void shouldListChannelsWithTheirBot() {
    Bot bot = new Bot(BotPlatform.DISCORD, "Bot");
    when(bots.list()).thenReturn(List.of(bot));
    when(repository.listGroups())
        .thenReturn(List.of(new GroupModel(bot.getId(), "deals", "123", OffsetDateTime.now())));

    assertEquals("Bot", application.listChannels().get(0).bot().getName());
  }
}
