package promo.bot.beedle_deals.controller.dto;

import promo.bot.beedle_deals.model.NewApiKey;


/** {@code key} is shown only once. */
public record CreatedApiKeyDTO(ApiKeyDTO apiKey, String key) {

  public static CreatedApiKeyDTO from(NewApiKey created) {
    return new CreatedApiKeyDTO(ApiKeyDTO.from(created.apiKey()), created.key());
  }

  // Keeps the key out of the logs.
  @Override
  public String toString() {
    return "CreatedApiKeyDTO[apiKey=%s]".formatted(apiKey);
  }
}
