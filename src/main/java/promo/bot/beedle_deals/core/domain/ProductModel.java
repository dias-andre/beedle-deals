package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@NoArgsConstructor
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

  private String affiliateUrl;
  private String imageUrl;
  private Integer priceInCents;
  private Integer discountPercent;

  @Column(columnDefinition = "VARCHAR", length = 255, nullable = false)
  private String generatedTitle;

  private String generatedDescription;

  @Column(updatable = false, nullable = false)
  private OffsetDateTime registeredAt;

  public ProductModel(String name, String affiliateUrl, String imageUrl, Integer priceInCents, Integer discountPercent) {
    this.name = name;
    this.affiliateUrl = affiliateUrl;
    this.imageUrl = imageUrl;
    this.priceInCents = priceInCents;
    this.discountPercent = discountPercent;
  }

  @PrePersist
  private void onCreate() {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.registeredAt = OffsetDateTime.now();
  }
}
