package com.example.library;
import com.example.library.service.CatalogService;

import com.example.library.author.Author;
import com.example.library.author.AuthorRepository;
import com.example.library.book.Book;
import com.example.library.book.BookRepository;

import com.example.library.inventory.BookCopy;
import com.example.library.inventory.BookCopyRepository;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;
class CatalogTest {
    @Test void serviceLivesWithBooks() {
        assertEquals("com.example.library.book", CatalogService.class.getPackageName());
    }

    @Test void mapsOnlyAvailableCopies() {
        var books = mock(BookRepository.class);
        var book = new Book("1", "Dune");
        book.authors.add(new Author("Herbert"));
        var copy = new BookCopy(book, "x");
        copy.state = BookCopy.State.BORROWED;
        book.copies.add(copy);
        when(books.findById(1L)).thenReturn(Optional.of(book));
        var view = new CatalogService(books, mock(AuthorRepository.class), mock(BookCopyRepository.class)).get(1L);
        assertEquals(List.of("Herbert"), view.authors());
        assertTrue(view.availableCopies().isEmpty());
    }
}
