package com.example.library.security;

import com.example.library.user.User;
import com.example.library.user.UserRepository;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.springframework.security.config.Customizer.withDefaults;
import static org.springframework.http.HttpMethod.*;
@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
        // Same-origin REST clients send a custom header. Never enable permissive CORS here.
        return http.csrf(csrf -> csrf.ignoringRequestMatchers(
                request -> "1".equals(request.getHeader("X-Library"))))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(GET, "/api/books", "/api/books/**").permitAll()
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/loans/*/return").hasAnyRole("STUDENT", "LIBRARIAN", "ADMIN")
                .requestMatchers(GET, "/api/loans").authenticated() /* TODO staff only */
                .requestMatchers("/api/loans/**").hasRole("STUDENT")
                .requestMatchers("/api/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .anyRequest().denyAll())
            .httpBasic(withDefaults()).build();
    }

    @Bean UserDetailsService accounts(UserRepository users) {
        return name -> {
            var account = users.findByUsername(name).orElseThrow(() -> new UsernameNotFoundException(name));
            return org.springframework.security.core.userdetails.User.withUsername(account.username)
                .password(account.passwordHash).roles(account.role).disabled(!account.enabled).build();
        };
    }
}
