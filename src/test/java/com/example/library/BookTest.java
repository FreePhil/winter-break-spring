package com.example.library;

import com.example.library.entity.Book;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
class BookTest {
    @Test void trimsTitle() {
        assertEquals("Dune", new Book(" Dune ").title());
    }

    @ParameterizedTest @ValueSource(strings = {"", "  "})
    void rejectsBlank(String title) {
        assertThrows(IllegalArgumentException.class, () -> new Book(title));
    }
}
