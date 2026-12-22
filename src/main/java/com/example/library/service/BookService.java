package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.repository.MemoryCatalog;
import java.util.*;

public class BookService {
    private final MemoryCatalog catalog = new MemoryCatalog();

    public List<Book> search(String query) {
        return catalog.all().stream()
            .filter(b -> b.title().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
            .toList();
    }
}
