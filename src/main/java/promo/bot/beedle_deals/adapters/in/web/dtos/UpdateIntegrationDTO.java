package promo.bot.beedle_deals.adapters.in.web.dtos;

/** What is missing keeps its current value. */
public record UpdateIntegrationDTO(String token, String model) {

  // Keeps the token out of the logs.
  @Override
  public String toString() {
    return "UpdateIntegrationDTO[model=%s]".formatted(model);
  }
}
