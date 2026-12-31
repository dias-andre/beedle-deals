package promo.bot.beedle_deals.core.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notifications", uniqueConstraints = @UniqueConstraint(name = "unique_platform_deal",
    columnNames = { "platform", "external_id", "price_in_cents" }))
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class NotificationModel {
  @Id
  private UUID id;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private ProductModel product;
  @Column(updatable = false, nullable = false, columnDefinition = "VARCHAR", length = 255)
  private String platform;
  @Column(updatable = false, nullable = false)
  private String externalId;

  private String affiliateUrl;
  private String imageUrl;
  private Integer priceInCents;
  private Integer discountPercent;

  // Copied from the channel, so that the history survives its removal.
  @Column(updatable = false)
  private String channelExternalId;
  @Column(updatable = false)
  private String channelName;

  // Copied too. Null when the sender is unknown.
  @Enumerated(EnumType.STRING)
  @Column(updatable = false, length = 20)
  private DealSender.Type senderType;
  @Column(updatable = false, length = 50)
  private String senderName;

  @Column(updatable = false, nullable = false)
  private OffsetDateTime notifiedAt;

  @PrePersist
  private void onCreate() {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.notifiedAt = OffsetDateTime.now();
  }
}
