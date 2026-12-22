package com.example.library.config;

import com.example.library.user.User;
import com.example.library.user.UserRepository;
import java.util.*;

import org.springframework.context.annotation.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
@Profile("dev")
public class DemoAccounts {
    @Bean CommandLineRunner seed(UserRepository users, PasswordEncoder encoder) {
        return args -> Map.of("sam", "STUDENT", "lee", "STUDENT", "desk", "LIBRARIAN", "admin", "ADMIN")
            .forEach((name, role) -> {
                if (users.findByUsername(name).isEmpty())
                    users.save(new User(name, encoder.encode("demo"), role));
            });
    }
}
