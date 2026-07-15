package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "products")
@Getter
@Setter
public class ProductModel {
  @Id
  private UUID id;

  @Column(updatable = false, columnDefinition = "VARCHAR", length = 255, nullable = false)
  private String tagSlug;

  @Column(updatable = false, columnDefinition = "VARCHAR", length = 255, nullable = false, unique = true)
  private String canonicalSlug;

  @Column(columnDefinition = "VARCHAR", length = 255, nullable = false)
  private String name;

  @Column(columnDefinition = "VARCHAR", length = 255, nullable = false)
  private String generatedTitle;

  private String generatedDescription;

  @Column(updatable = false, nullable = false)
  private OffsetDateTime registeredAt;

  @PrePersist
  private void onCreate() {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.registeredAt = OffsetDateTime.now();
  }
}
