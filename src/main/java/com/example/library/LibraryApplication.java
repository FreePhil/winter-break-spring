package com.example.library;

import com.example.library.repository.MemoryCatalog;
import com.example.library.service.BookService;

public class LibraryApplication {
    public static void main(String[] args) {
        System.out.println(new BookService(new MemoryCatalog()).search("du"));
    }
}
