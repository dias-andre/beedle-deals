package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.domain.BotSummary;
import promo.bot.beedle_deals.core.domain.BotsStatus;

import java.util.List;
import java.util.UUID;

public interface BotUseCases {
  List<BotSummary> list();

  BotsStatus status();

  /** Stores the bot only when its platform accepts the token. */
  BotSummary add(BotPlatform platform, String name, String token);

  /** What is null or blank keeps its value. Without any, it only tests the connection. */
  BotSummary update(UUID id, String name, String token);

  /** Also removes its channels. The history is kept. */
  void remove(UUID id);

  /** Connects every bot. Failures are recorded, not thrown. */
  void connectAll();

  /** Connects again the bots whose platform could not be reached. */
  void retryUnavailable();
}
