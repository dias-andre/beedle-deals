package promo.bot.beedle_deals.model;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

/** A title, normalized, that a store used for a product. */
@Entity
@Table(name = "product_title", uniqueConstraints = @UniqueConstraint(name = "unique_store_title",
    columnNames = { "store", "title_key" }))
@Getter
@NoArgsConstructor
public class ProductTitle {
  @Id
  private UUID id;

  @Column(updatable = false, nullable = false)
  private String store;

  @Column(updatable = false, nullable = false, columnDefinition = "TEXT")
  private String titleKey;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private ProductModel product;

  public ProductTitle(String store, String titleKey, ProductModel product) {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.store = store;
    this.titleKey = titleKey;
    this.product = product;
  }
}
