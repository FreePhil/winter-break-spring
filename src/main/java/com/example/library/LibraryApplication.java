package com.example.library;

import com.example.library.service.BookService;

public class LibraryApplication {
    public static void main(String[] args) {
        System.out.println(new BookService().search("du"));
    }
}
