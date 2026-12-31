package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.exception.NotFoundException;
import promo.bot.beedle_deals.model.Category;
import promo.bot.beedle_deals.model.GroupModel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class GroupRepository {

    @PersistenceContext
    private EntityManager entityManager;
    public GroupModel saveGroup(GroupModel gp) {
        entityManager.persist(gp);
        return gp;
    }
    public boolean deleteGroup(UUID id) {
        return find(id).map(group -> {
            entityManager.remove(group);
            return true;
        }).orElse(false);
    }
    public void deleteByBot(UUID botId) {
        entityManager.createQuery("SELECT c FROM GroupModel c WHERE c.botId = :botId", GroupModel.class)
                .setParameter("botId", botId)
                .getResultList()
                .forEach(entityManager::remove);
    }
    public Optional<GroupModel> find(UUID id) {
        return Optional.ofNullable(entityManager.find(GroupModel.class, id));
    }
    public Optional<GroupModel> find(UUID botId, String externalId) {
        GroupModel group = entityManager.createQuery(
                "SELECT c FROM GroupModel c WHERE c.botId = :botId AND c.externalId = :externalId", GroupModel.class)
                .setParameter("botId", botId)
                .setParameter("externalId", externalId)
                .getSingleResultOrNull();
        return Optional.ofNullable(group);
    }
    public List<GroupModel> listGroups() {
        return entityManager.createQuery("SELECT c FROM GroupModel c ORDER BY c.name, c.externalId", GroupModel.class)
                .getResultList();
    }
    @SuppressWarnings("unchecked")
    public List<GroupModel> listGroupsByCategory(Category category) {
        return entityManager.createNativeQuery("""
            SELECT c.* FROM chats c
            INNER JOIN chats_categories cc ON cc.chat_id = c.id
            WHERE cc.category_name = :category_name
        """, GroupModel.class)
                .setParameter("category_name", category.name())
                .getResultList();
    }
    public void addGroupCategory(Category category, GroupModel group) {
        int affectedLines = entityManager.createNativeQuery("""
            INSERT INTO chats_categories (chat_id, category_name)
            SELECT id, :category_name FROM chats WHERE id = :id
        """)
                .setParameter("category_name", category.name())
                .setParameter("id", group.getId())
                .executeUpdate();

        if(affectedLines == 0) {
            throw new NotFoundException("Group with externalId: %s, not found!".formatted(group.getExternalId()));
        }
    }
    public void removeGroupCategory(Category category, GroupModel group) {
        int affectedLines = entityManager.createNativeQuery("""
            DELETE FROM chats_categories 
            WHERE category_name = :category_name
            AND chat_id = :id
        """)
                .setParameter("category_name", category.name())
                .setParameter("id", group.getId())
                .executeUpdate();

        if(affectedLines == 0) {
            throw new NotFoundException("Group with externalId: %s, not found!".formatted(group.getExternalId()));
        }
    }
}
