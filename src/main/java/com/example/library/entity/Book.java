package com.example.library.entity;


import jakarta.persistence.*;
@Entity
@Table(name = "books")
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true)
    public String isbn;
    @Column(nullable = false)
    public String title;

    protected Book() {}
    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }
}
