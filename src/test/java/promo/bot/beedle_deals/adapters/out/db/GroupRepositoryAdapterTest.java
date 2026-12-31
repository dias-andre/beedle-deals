package promo.bot.beedle_deals.adapters.out.db;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import promo.bot.beedle_deals.core.domain.Category;
import promo.bot.beedle_deals.core.domain.GroupModel;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DataJpaTest
@Import(GroupRepositoryAdapter.class)
@ActiveProfiles("test")
public class GroupRepositoryAdapterTest {

    private static final UUID BOT = UUID.randomUUID();

    @Autowired
    private GroupRepositoryAdapter adapter;

    @Test
    void shouldSaveAndRetrieveGroupFromDatabase() {
        GroupModel gp = new GroupModel(BOT, "deals-group","discord-000", OffsetDateTime.now());
        this.adapter.saveGroup(gp);
        Optional<GroupModel> savedGp = adapter.find(BOT, "discord-000");
        assertTrue(savedGp.isPresent());
        assertEquals("discord-000", savedGp.get().getExternalId());
    }

    @Test
    void shouldSaveAndDeleteGroup() {
        GroupModel gp = new GroupModel(BOT, "deals-group", "123", OffsetDateTime.now());
        this.adapter.saveGroup(gp);
        boolean result = this.adapter.deleteGroup(gp.getId());
        assertTrue(result);
    }

    @Test
    void shouldDeleteGroupWithCategories() {
        var gp = this.adapter.saveGroup(new GroupModel(BOT, "games", "123", OffsetDateTime.now(), List.of(Category.GAMES)));
        assertTrue(this.adapter.deleteGroup(gp.getId()));
        assertTrue(this.adapter.listGroupsByCategory(Category.GAMES).isEmpty());
    }

    @Test
    void shouldListGroupsByName() {
        this.adapter.saveGroup(new GroupModel(BOT, "tech", "1", OffsetDateTime.now()));
        this.adapter.saveGroup(new GroupModel(BOT, "games", "2", OffsetDateTime.now()));
        assertEquals(List.of("games", "tech"), this.adapter.listGroups().stream().map(GroupModel::getName).toList());
    }

    @Test
    void shouldGetEmptyGroupFromDb() {
        Optional<GroupModel> gp = this.adapter.find(BOT, "unknown");
        assertFalse(gp.isPresent());
    }

    @Test
    void shouldCreateGroupWithCategory() {
        GroupModel gp = new GroupModel(BOT, "game-group", "1231231212", OffsetDateTime.now(), List.of(Category.GAMES));
        this.adapter.saveGroup(gp);
        List<GroupModel> groupList = this.adapter.listGroupsByCategory(Category.GAMES);
        assertEquals(gp.getExternalId(), groupList.get(0).getExternalId());
    }

    @Test
    void shouldAddCategory() {
        GroupModel gp = new GroupModel(BOT, "hardware-group", "!23232", OffsetDateTime.now());
        this.adapter.saveGroup(gp);
        this.adapter.addGroupCategory(Category.HARDWARE, gp);
        List<GroupModel> grouplist = this.adapter.listGroupsByCategory(Category.HARDWARE);
        assertEquals(gp.getExternalId(), grouplist.get(0).getExternalId());
    }

    @Test
    void shouldRemoveCategory() {
        GroupModel gp = new GroupModel(BOT, "eletronic-group", "434343", OffsetDateTime.now(), List.of(Category.ELECTRONICS));
        this.adapter.saveGroup(gp);
        this.adapter.removeGroupCategory(Category.ELECTRONICS, gp);
        List<GroupModel> groupList = this.adapter.listGroupsByCategory(Category.ELECTRONICS);
        assertEquals(0, groupList.size());
    }
}
