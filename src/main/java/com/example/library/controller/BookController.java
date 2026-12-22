package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.service.BookService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService books;

    public BookController(BookService books) { this.books = books; }

    @GetMapping
    public List<Book> list(@RequestParam(defaultValue = "") String q) {
        return books.search("") /* TODO pass the query */;
    }
}
