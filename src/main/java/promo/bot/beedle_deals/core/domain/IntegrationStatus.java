package promo.bot.beedle_deals.core.domain;

import java.time.OffsetDateTime;

/**
 * Never carries the token. {@code problem} is null when the service accepted the current token. {@code active} is
 * false for an AI that is not the one writing the posts.
 */
public record IntegrationStatus(IntegrationProvider provider, Source source, String lastFour, String model,
    String problem, boolean active, StoredToken stored) {

  /** Where the token in use comes from. */
  public enum Source {
    PANEL, ENVIRONMENT, NONE
  }

  /** The token saved by the panel, even when it can no longer be read. Null when the database has none. */
  public record StoredToken(String lastFour, OffsetDateTime updatedAt) {
  }

  public boolean configured() {
    return source != Source.NONE;
  }
}
