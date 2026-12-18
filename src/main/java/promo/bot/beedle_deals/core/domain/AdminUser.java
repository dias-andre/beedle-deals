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

  @Column(nullable = false)
  private String passwordHash;

  @Column(nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  // Mirrors the unique column of the migration: only one admin can exist.
  @Column(nullable = false, unique = true, updatable = false)
  private boolean singleton = true;

  public AdminUser(String passwordHash, OffsetDateTime createdAt) {
    this.passwordHash = passwordHash;
    this.createdAt = createdAt;
  }

  @PrePersist
  protected void onCreate() {
    this.id = UuidCreator.getTimeOrderedEpoch();
  }
}
