package com.example.library.inventory;

import com.example.library.book.Book;

import jakarta.persistence.*;
@Entity
@Table(name = "book_copies")
public class BookCopy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public enum State { AVAILABLE, BORROWED, RETIRED }
    @Column(nullable = false, unique = true)
    public String barcode;
    @ManyToOne(optional = false)
    public Book book;
    @Enumerated(EnumType.STRING)
    public State state = State.AVAILABLE;

    protected BookCopy() {}
    public BookCopy(Book book, String barcode) {
        this.book = book;
        this.barcode = barcode;
    }

}
