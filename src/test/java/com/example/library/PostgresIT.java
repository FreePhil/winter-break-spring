package com.example.library;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
@SpringBootTest
class PostgresIT extends Database {
    @Test void connects(@Autowired JdbcTemplate jdbc) {
        assertEquals(db.getDatabaseName(), jdbc.queryForObject("select current_database()", String.class));
    }
}
