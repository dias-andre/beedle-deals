package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** A channel of one bot. Two bots can be in the same channel of the platform. */
@Entity
@Table(name = "chats", uniqueConstraints = @UniqueConstraint(name = "unique_bot_channel",
    columnNames = { "bot_id", "external_id" }))
@Getter
@NoArgsConstructor
public class GroupModel {

  @Id
  private UUID id;

  @Column(nullable = false, updatable = false)
  private UUID botId;

  private String name;

  @Column(updatable = false)
  private String externalId;

  @Column(updatable = false)
  private OffsetDateTime registeredAt;

  @ElementCollection(targetClass = Category.class, fetch = FetchType.EAGER)
  @CollectionTable(name = "chats_categories", joinColumns = @JoinColumn(name = "chat_id"))
  @Enumerated(EnumType.STRING)
  @Column(name = "category_name")
  private List<Category> categories;

  public GroupModel(UUID botId, String name, String externalId, OffsetDateTime registeredAt) {
    this(botId, name, externalId, registeredAt, List.of());
  }

  public GroupModel(UUID botId, String name, String externalId, OffsetDateTime registeredAt,
      List<Category> categories) {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.botId = botId;
    this.name = name;
    this.externalId = externalId;
    this.registeredAt = registeredAt;
    this.categories = new java.util.ArrayList<>(categories);
  }
}
