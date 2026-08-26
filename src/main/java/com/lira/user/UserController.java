package com.lira.user;

import com.lira.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;
    private final CurrentUser currentUser;

    public UserController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping("/users/me")
    public UserDto me() {
        return userService.getById(currentUser.id());
    }

    @PatchMapping("/users/me")
    public UserDto updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(currentUser.id(), request);
    }

    @GetMapping("/users")
    public List<UserDto> list(@RequestParam(required = false) Long projectId) {
        return userService.listAll(projectId);
    }

    @GetMapping("/users/{id}")
    public UserDto getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public UserDto create(@Valid @RequestBody CreateUserRequest request,
                          @RequestParam Long projectId) {
        return userService.create(request, projectId);
    }

    @PatchMapping("/users/{id}")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public UserDto update(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        return userService.adminUpdate(id, request);
    }
}
