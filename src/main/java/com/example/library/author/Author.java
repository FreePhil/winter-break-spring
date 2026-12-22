package com.example.library.author;

import com.example.library.book.Book;
import java.util.*;

import jakarta.persistence.*;
@Entity
@Table(name = "authors")
public class Author {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String name;
    @ManyToMany(mappedBy = "authors")
    public Set<Book> books = new LinkedHashSet<>();

    protected Author() {}
    public Author(String name) { this.name = name; }

}
