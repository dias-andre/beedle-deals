package promo.bot.beedle_deals.core.domain;

/** Token and model in use. Both can be null; only AI providers have a model. */
public record IntegrationSettings(String token, String model) {

  public boolean hasToken() {
    return token != null && !token.isBlank();
  }

  // Keeps the token out of the logs.
  @Override
  public String toString() {
    return "IntegrationSettings[model=%s]".formatted(model);
  }
}
