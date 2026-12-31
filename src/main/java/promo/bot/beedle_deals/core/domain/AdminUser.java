package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "admin_user")
@Getter
@NoArgsConstructor
public class AdminUser {

  @Id
  private UUID id;

  @Column(nullable = false, unique = true, updatable = false, length = 50)
  private String username;

  @Column(nullable = false)
  private String passwordHash;

  // Sessions opened with an older version are no longer valid.
  @Column(nullable = false)
  private int sessionVersion;

  @Column(nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  public AdminUser(String username, String passwordHash, OffsetDateTime createdAt) {
    this.username = username;
    this.passwordHash = passwordHash;
    this.createdAt = createdAt;
  }

  public void changePassword(String passwordHash) {
    this.passwordHash = passwordHash;
    this.sessionVersion++;
  }

  @PrePersist
  protected void onCreate() {
    this.id = UuidCreator.getTimeOrderedEpoch();
  }
}
