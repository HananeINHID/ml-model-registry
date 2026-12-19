package ma.inpt.mlregistry.controller;

import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<UserPreviewDTO> getUsers(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {
        return userService.getUsers(page, Math.min(limit, 100));
    }

    @GetMapping("/{id}")
    public UserFullDto getUser(@PathVariable String id) {
        return userService.getUser(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserFullDto createUser(@Valid @RequestBody UserCreateDto dto) {
        return userService.createUser(dto);
    }

    @PatchMapping("/{id}")
    public UserFullDto updateUser(@PathVariable String id, @Valid @RequestBody UserUpdateDto dto) {
        return userService.updateUser(id, dto);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteUser(@PathVariable String id) {
        return Map.of("id", userService.deleteUser(id));
    }
}
