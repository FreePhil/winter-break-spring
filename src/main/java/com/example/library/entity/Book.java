package com.example.library.entity;


public record Book(String title) {
    public Book {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title required");
        title = title.strip();
    }
}
