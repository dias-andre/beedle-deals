package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * One deal posted to one channel. The bot and the channel are copied, so that the history survives their removal.
 */
@Entity
@Table(name = "delivery", uniqueConstraints = @UniqueConstraint(name = "unique_deal_destination",
    columnNames = { "deal_id", "bot_id", "channel_external_id" }))
@Getter
@NoArgsConstructor
public class Delivery {
  @Id
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deal_id", nullable = false)
  private Deal deal;

  // The fields about the bot and the channel are null in deals sent before they were stored.
  @Column(updatable = false)
  private UUID botId;
  @Column(updatable = false, length = 50)
  private String botName;
  @Enumerated(EnumType.STRING)
  @Column(updatable = false, length = 20)
  private BotPlatform botPlatform;
  @Column(updatable = false)
  private String channelExternalId;
  @Column(updatable = false)
  private String channelName;

  // Null when the sender is unknown.
  @Enumerated(EnumType.STRING)
  @Column(updatable = false, length = 20)
  private DealSender.Type senderType;
  @Column(updatable = false, length = 50)
  private String senderName;

  @Column(updatable = false, nullable = false)
  private OffsetDateTime sentAt;

  public Delivery(Deal deal, Bot bot, GroupModel channel, DealSender sender) {
    this.id = UuidCreator.getTimeOrderedEpoch();
    this.deal = deal;
    this.botId = bot.getId();
    this.botName = bot.getName();
    this.botPlatform = bot.getPlatform();
    this.channelExternalId = channel.getExternalId();
    this.channelName = channel.getName();
    if (sender != null) {
      this.senderType = sender.type();
      this.senderName = sender.name();
    }
    this.sentAt = OffsetDateTime.now();
  }
}
