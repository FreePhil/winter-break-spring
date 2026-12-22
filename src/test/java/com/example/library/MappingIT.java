package com.example.library;

import com.example.library.entity.Book;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import jakarta.persistence.EntityManager;
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MappingIT extends Database {
    @Autowired EntityManager em;
    @Autowired BookRepository books;

    @Test void searchesIgnoringCase() {
        books.save(new Book("isbn1", "Dune"));
        assertEquals(1, books.findByTitleContainingIgnoreCase("DU").size());
    }
}
