package com.example.library;

import com.example.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest
class BootTest {
    @Test void findsCatalog(@Autowired BookService books, @Autowired org.springframework.core.env.Environment env) {
        assertEquals("library", env.getProperty("spring.application.name"));
        assertEquals(1, books.search("du").size());
    }
}
