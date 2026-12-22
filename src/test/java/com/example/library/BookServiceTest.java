package com.example.library;

import com.example.library.entity.Book;
import com.example.library.repository.Catalog;
import com.example.library.service.BookService;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;
class BookServiceTest {
    @Test void searchesInjectedCatalog() {
        Catalog catalog = mock(Catalog.class);
        Book book = new Book("Clean Code");
        when(catalog.all()).thenReturn(List.of(book, new Book("Emma")));
        assertEquals(List.of(book), new BookService(catalog).search("CODE"));
        verify(catalog).all();
    }
}
