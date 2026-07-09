package promo.bot.beedle_deals.core.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import org.jspecify.annotations.NonNull;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "chats")
public class GroupModel {

    @Id
    private UUID id;

    private String name;

    @Column(updatable = false)
    private String externalId;

    @Column(updatable = false)
    private OffsetDateTime registeredAt;

    @ElementCollection(targetClass = Category.class, fetch = FetchType.EAGER)
    @CollectionTable(
            name = "chats_categories",
            joinColumns = @JoinColumn(name = "chat_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "category_name")
    private List<Category> categories;

    public GroupModel() {}

    public GroupModel(String name, String externalId, OffsetDateTime registeredAt) {
        this.name = name;
        this.externalId = externalId;
        this.registeredAt = registeredAt;
    }

    public GroupModel(String name, String externalId, OffsetDateTime registeredAt, List<Category> categories) {
        this.name = name;
        this.externalId = externalId;
        this.registeredAt = registeredAt;
        this.categories = categories;
    }

    @PrePersist
    protected void onCreate() {
        this.id = UuidCreator.getTimeOrderedEpoch();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExternalId() {
        return externalId;
    }

    public OffsetDateTime getRegisteredAt() {
        return registeredAt;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }
}
