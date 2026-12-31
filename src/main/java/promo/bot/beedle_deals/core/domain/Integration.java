package promo.bot.beedle_deals.core.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/** What the panel configured for a provider. The token is encrypted, and null when only the model was changed. */
@Entity
@Table(name = "integration")
@Getter
@NoArgsConstructor
public class Integration {

  @Id
  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private IntegrationProvider provider;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, updatable = false, length = 20)
  private IntegrationProvider.Type type;

  @Column(columnDefinition = "TEXT")
  private String encryptedToken;

  @Column(length = 4)
  private String lastFour;

  @Column(length = 100)
  private String model;

  @Column(nullable = false)
  private boolean active;

  @Column(nullable = false)
  private OffsetDateTime updatedAt;

  public Integration(IntegrationProvider provider) {
    this.provider = provider;
    this.type = provider.getType();
    // There is a single notification service, but the AI in use is chosen among several.
    this.active = provider.getType() != IntegrationProvider.Type.LLM;
    this.updatedAt = OffsetDateTime.now();
  }

  public void changeToken(String encryptedToken, String lastFour) {
    this.encryptedToken = encryptedToken;
    this.lastFour = lastFour;
    this.updatedAt = OffsetDateTime.now();
  }

  public void changeActive(boolean active) {
    this.active = active;
    this.updatedAt = OffsetDateTime.now();
  }

  public void changeModel(String model) {
    this.model = model;
    this.updatedAt = OffsetDateTime.now();
  }
}
