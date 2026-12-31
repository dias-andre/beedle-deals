package promo.bot.beedle_deals.adapters.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import promo.bot.beedle_deals.adapters.in.web.dtos.GroupDTO;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.util.List;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupController {
    private final GroupUseCases groups;

    public GroupController(GroupUseCases groups) {
        this.groups = groups;
    }

    @GetMapping
    public List<GroupDTO> list() {
        return groups.listGroups().stream().map(GroupDTO::from).toList();
    }

    @DeleteMapping("/{externalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String externalId) {
        if (!groups.deleteGroup(externalId)) {
            throw new NotFoundException("Channel %s not found".formatted(externalId));
        }
    }
}
