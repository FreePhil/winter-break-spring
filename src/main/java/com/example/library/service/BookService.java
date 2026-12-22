package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.repository.Catalog;
import com.example.library.repository.MemoryCatalog;
import java.util.*;

public class BookService {
    private final Catalog catalog;

    public BookService(Catalog catalog) {
        this.catalog = new MemoryCatalog(); // TODO Use the supplied dependency.
    }

    public List<Book> search(String query) {
        return catalog.all().stream()
            .filter(b -> b.title().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
            .toList();
    }
}
