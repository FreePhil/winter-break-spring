package com.example.library.user;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@RestController
@RequestMapping("/api/users")
public class AccountController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AccountController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public record Input(@NotBlank String username, @Size(min=8, max=48) @NotNull String password,
                        @NotNull @Pattern(regexp="STUDENT|LIBRARIAN|ADMIN") String role) {}

    @PostMapping
    public Long create(@Valid @RequestBody Input body) {
        return users.save(new User(body.username(), encoder.encode(body.password()), body.role())).id;
    }

    @Transactional
    @PutMapping("/{id}/enabled")
    public void enable(@PathVariable Long id, @RequestParam boolean value) {
        users.findById(id).orElseThrow().enabled = value;
    }
}
