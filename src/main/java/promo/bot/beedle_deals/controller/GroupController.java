package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.GroupDTO;
import promo.bot.beedle_deals.exception.NotFoundException;
import promo.bot.beedle_deals.service.GroupService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupController {
    private final GroupService groups;

    public GroupController(GroupService groups) {
        this.groups = groups;
    }

    @GetMapping
    public List<GroupDTO> list() {
        return groups.listChannels().stream().map(GroupDTO::from).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        if (!groups.deleteGroup(id)) {
            throw new NotFoundException("Channel %s not found".formatted(id));
        }
    }
}
