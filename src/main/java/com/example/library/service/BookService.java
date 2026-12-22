package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.repository.Catalog;
import java.util.*;
import org.springframework.stereotype.Service;

@org.springframework.stereotype.Service
public class BookService {
    private final Catalog catalog;

    public BookService(Catalog catalog) {
        this.catalog = catalog;
    }

    public List<Book> search(String query) {
        return catalog.all().stream()
            .filter(b -> b.title().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
            .toList();
    }
}
