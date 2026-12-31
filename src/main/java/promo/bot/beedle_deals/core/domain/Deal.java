package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/** What is announced. The same one can be delivered to several channels. */
@Entity
@Table(name = "deal", uniqueConstraints = @UniqueConstraint(name = "unique_store_deal",
    columnNames = { "store", "external_id", "price_in_cents" }))
@Getter
@NoArgsConstructor
public class Deal {
  @Id
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private ProductModel product;

  @Column(updatable = false, nullable = false)
  private String store;

  @Column(updatable = false, nullable = false)
  private String externalId;

  @Column(updatable = false, nullable = false)
  private Integer priceInCents;

  private String affiliateUrl;
  private String imageUrl;
  private Integer discountPercent;

  @Column(updatable = false, nullable = false)
  private OffsetDateTime createdAt;

  public Deal(ProductModel product, String store, String externalId, Integer priceInCents) {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.product = product;
    this.store = store;
    this.externalId = externalId;
    this.priceInCents = priceInCents;
    this.createdAt = OffsetDateTime.now();
  }

  /** The latest request wins, so that a corrected link or image is used from now on. */
  public void update(String affiliateUrl, String imageUrl, Integer discountPercent) {
    this.affiliateUrl = affiliateUrl;
    this.imageUrl = imageUrl;
    this.discountPercent = discountPercent;
  }
}
