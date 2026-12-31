package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "bot")
@Getter
@NoArgsConstructor
public class Bot {
  @Id
  private UUID id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, updatable = false, length = 20)
  private BotPlatform platform;

  @Column(nullable = false, length = 50)
  private String name;

  /** Null only in the sample data, which never connects. */
  @Column(columnDefinition = "TEXT")
  private String encryptedToken;

  @Column(length = 4)
  private String lastFour;

  @Column(nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  public Bot(BotPlatform platform, String name) {
    // Set here, because the token is encrypted for this id before the bot is stored.
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.platform = platform;
    this.name = name;
    this.createdAt = OffsetDateTime.now();
  }

  public void rename(String name) {
    this.name = name;
  }

  public void changeToken(String encryptedToken, String lastFour) {
    this.encryptedToken = encryptedToken;
    this.lastFour = lastFour;
  }
}
