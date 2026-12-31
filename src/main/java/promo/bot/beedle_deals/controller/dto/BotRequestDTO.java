package promo.bot.beedle_deals.controller.dto;

import promo.bot.beedle_deals.model.BotPlatform;


/** The platform is only used to create a bot. In an update, what is missing keeps its value. */
public record BotRequestDTO(BotPlatform platform, String name, String token) {

  // Keeps the token out of the logs.
  @Override
  public String toString() {
    return "BotRequestDTO[platform=%s, name=%s]".formatted(platform, name);
  }
}
