package promo.bot.beedle_deals.core.domain;

/** Services whose tokens are configured in the panel. */
public enum IntegrationProvider {
  DISCORD(Type.NOTIFICATION),
  ANTHROPIC(Type.LLM),
  GROQ(Type.LLM);

  public enum Type {
    NOTIFICATION, LLM
  }

  private final Type type;

  IntegrationProvider(Type type) {
    this.type = type;
  }

  public Type getType() {
    return type;
  }
}
