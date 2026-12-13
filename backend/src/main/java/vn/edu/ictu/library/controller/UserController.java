package vn.edu.ictu.library.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService users;

    @GetMapping("/me")
    public UserDto me(Principal p) {
        return users.me(p.getName());
    }

    @GetMapping
    public List<UserDto> list() {
        return users.list();
    }

    @PutMapping("/{id}/role")
    public UserDto setRole(Principal p, @PathVariable Long id, @Valid @RequestBody RoleRequest r) {
        return users.setRole(p.getName(), id, r.role());
    }

    @PutMapping("/{id}/active")
    public UserDto setActive(Principal p, @PathVariable Long id, @Valid @RequestBody ActiveRequest r) {
        return users.setActive(p.getName(), id, r.active());
    }
}
