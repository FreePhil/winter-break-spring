package com.example.library.service;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.BookCopy;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookCopyRepository;
import com.example.library.repository.BookRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CatalogService {
    private final BookRepository books;
    private final AuthorRepository authors;
    private final BookCopyRepository copies;

    public CatalogService(BookRepository books, AuthorRepository authors, BookCopyRepository copies) {
        this.books = books;
        this.authors = authors;
        this.copies = copies;
    }

    public record View(Long id, String isbn, String title, List<String> authors, List<Long> availableCopies) {}

    private View view(Book book) {
        return new View(book.id, book.isbn, book.title,
            book.authors.stream().map(a -> a.name).sorted().toList(),
            book.copies.stream().filter(c -> c.state == BookCopy.State.AVAILABLE).map(c -> c.id).toList());
    }

    public List<View> search(String q, int page) {
        return books.findByTitleContainingIgnoreCase(q, org.springframework.data.domain.PageRequest.of(page, 20, org.springframework.data.domain.Sort.by("id")))
            .stream().map(this::view).toList();
    }

    public View get(Long id) { return view(books.findById(id).orElseThrow()); }

    public View save(Long id, String isbn, String title, Set<Long> authorIds) {
        var book = id == null ? new Book(isbn, title) : books.findById(id).orElseThrow();
        book.title = title;
        book.isbn = isbn;
        book.authors.clear();
        for (Long key : authorIds) book.authors.add(authors.findById(key).orElseThrow());
        return view(books.save(book));
    }

    public void delete(Long id) {
        var book = books.findById(id).orElseThrow();
        if (!book.copies.isEmpty()) throw new IllegalStateException("Copies exist");
        books.delete(book);
    }

    public Long author(String name) { return authors.save(new Author(name)).id; }

    public void removeAuthor(Long id) {
        var author = authors.findById(id).orElseThrow();
        if (!author.books.isEmpty()) throw new IllegalStateException("Author in use");
        authors.delete(author);
    }

    public Long addCopy(Long id, String barcode) {
        return copies.save(new BookCopy(books.findById(id).orElseThrow(), barcode)).id;
    }

    public void retire(Long id) {
        var copy = copies.findLockedById(id).orElseThrow();
        if (copy.state == BookCopy.State.BORROWED) throw new IllegalStateException("On loan");
        copy.state = BookCopy.State.RETIRED;
    }
}
