package com.example.library;


import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
abstract class Database {
    static final PostgreSQLContainer db = new PostgreSQLContainer("postgres:18-alpine");

    @DynamicPropertySource
    static void connect(DynamicPropertyRegistry properties) {
        db.start();
        properties.add("spring.datasource.url", () -> "jdbc:postgresql://localhost:1/unconfigured" /* TODO use the mapped URL */);
        properties.add("spring.datasource.username", db::getUsername);
        properties.add("spring.datasource.password", db::getPassword);
    }
}
