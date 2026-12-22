package com.example.library.security;

import com.example.library.user.User;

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
                .requestMatchers(GET, "/api/books", "/api/books/**").authenticated() /* TODO public reads */
                .anyRequest().authenticated())
            .httpBasic(withDefaults()).build();
    }

    @Bean UserDetailsService accounts(PasswordEncoder encoder) {
        return new org.springframework.security.provisioning.InMemoryUserDetailsManager(
            org.springframework.security.core.userdetails.User.withUsername("desk")
                .password(encoder.encode("demo")).roles("LIBRARIAN").build());
    }
}
