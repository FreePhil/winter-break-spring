package com.example.library.repository;

import com.example.library.entity.Book;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
public interface BookRepository extends JpaRepository<Book, Long> {
    // TODO Replace the case-sensitive query with a derived query.
    @org.springframework.data.jpa.repository.Query("select b from Book b where b.title like concat('%', ?1, '%')")
    List<Book> findByTitleContainingIgnoreCase(String title);
}
