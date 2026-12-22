package com.example.library.repository;

import com.example.library.entity.Book;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContainingIgnoreCase(String title, org.springframework.data.domain.Pageable page);
}
