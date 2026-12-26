package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Lets an external system use the API. Only the hash of the key is known. */
@Entity
@Table(name = "api_key")
@Getter
@NoArgsConstructor
public class ApiKey {

  @Id
  private UUID id;

  @Column(nullable = false, updatable = false, length = 50)
  private String name;

  @Column(nullable = false, unique = true, updatable = false, length = 64)
  private String keyHash;

  @Column(nullable = false, updatable = false, length = 20)
  private String prefix;

  @Column(nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  private OffsetDateTime lastUsedAt;

  private OffsetDateTime revokedAt;

  public ApiKey(String name, String keyHash, String prefix, OffsetDateTime createdAt) {
    this.name = name;
    this.keyHash = keyHash;
    this.prefix = prefix;
    this.createdAt = createdAt;
  }

  public boolean isRevoked() {
    return revokedAt != null;
  }

  public void revoke(OffsetDateTime when) {
    if (!isRevoked()) {
      this.revokedAt = when;
    }
  }

  public void markUsed(OffsetDateTime when) {
    this.lastUsedAt = when;
  }

  @PrePersist
  protected void onCreate() {
    this.id = UuidCreator.getTimeOrderedEpoch();
  }
}
