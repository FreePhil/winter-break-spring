package com.example.library.controller;

import com.example.library.repository.BookRepository;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookRepository books;

    public BookController(BookRepository books) { this.books = books; }

    @GetMapping
    public List<String> list(@RequestParam(defaultValue = "") String q) {
        return books.findByTitleContainingIgnoreCase(q).stream().map(book -> book.title).toList();
    }
}
