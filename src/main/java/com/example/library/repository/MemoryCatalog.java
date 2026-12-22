package com.example.library.repository;

import com.example.library.entity.Book;
import java.util.*;

public class MemoryCatalog implements Catalog {
    public List<Book> all() {
        return List.of(new Book("Dune"), new Book("Emma"));
    }
}
