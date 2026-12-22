package com.example.library.book;

import com.example.library.author.Author;
import com.example.library.inventory.BookCopy;
import java.util.*;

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

    @ManyToMany
    @JoinTable(name = "book_author", joinColumns = @JoinColumn(name = "book_id"),
        inverseJoinColumns = @JoinColumn(name = "author_id"))
    public Set<Author> authors = new LinkedHashSet<>();

    @OneToMany(mappedBy = "book")
    public List<BookCopy> copies = new ArrayList<>();

    protected Book() {}
    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }
}
