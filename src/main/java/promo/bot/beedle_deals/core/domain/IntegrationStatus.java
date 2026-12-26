package promo.bot.beedle_deals.core.domain;

/** Never carries the token. {@code problem} is null when the service accepted the current token. */
public record IntegrationStatus(IntegrationProvider provider, Source source, String lastFour, String model,
    String problem) {

  /** Where the token in use comes from. */
  public enum Source {
    PANEL, ENVIRONMENT, NONE
  }

  public boolean configured() {
    return source != Source.NONE;
  }
}
