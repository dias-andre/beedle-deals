package promo.bot.beedle_deals.core.domain;

/** Who sent a deal: an external system with an API key, or a panel user. */
public record DealSender(Type type, String name) {
  public enum Type {
    API_KEY, USER
  }
}
