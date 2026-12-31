package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.NewUserDTO;
import promo.bot.beedle_deals.controller.dto.UserDTO;
import promo.bot.beedle_deals.service.AdminAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final AdminAuthService auth;

    public UserController(AdminAuthService auth) {
        this.auth = auth;
    }

    @GetMapping
    public List<UserDTO> list() {
        return auth.listUsers().stream().map(UserDTO::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO create(@Valid @RequestBody NewUserDTO dto) {
        return UserDTO.from(auth.createUser(dto.username(), dto.password()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        auth.deleteUser(id);
    }
}
