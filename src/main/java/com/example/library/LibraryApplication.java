package com.example.library;

import com.example.library.repository.Catalog;
import com.example.library.repository.MemoryCatalog;
import com.example.library.service.BookService;

import org.springframework.context.annotation.*;
@Configuration
public class LibraryApplication {
    @Bean Catalog catalog() { return new MemoryCatalog(); }
    /* TODO register factory */ BookService books(Catalog catalog) { return new BookService(catalog); }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(LibraryApplication.class)) {
            System.out.println(context.getBean(BookService.class).search("du"));
        }
    }
}
