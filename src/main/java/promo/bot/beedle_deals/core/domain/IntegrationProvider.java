package promo.bot.beedle_deals.core.domain;

/** Services whose tokens are configured in the panel. */
public enum IntegrationProvider {
  ANTHROPIC(Type.LLM),
  GROQ(Type.LLM);

  public enum Type {
    LLM
  }

  private final Type type;

  IntegrationProvider(Type type) {
    this.type = type;
  }

  public Type getType() {
    return type;
  }
}
