package com.example.library;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.BookCopy;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookCopyRepository;
import com.example.library.repository.BookRepository;
import com.example.library.service.CatalogService;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;
class CatalogTest {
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
