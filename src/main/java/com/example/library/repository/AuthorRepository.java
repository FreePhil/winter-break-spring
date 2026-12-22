package com.example.library.repository;

import com.example.library.entity.Author;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
public interface AuthorRepository extends JpaRepository<Author, Long> {
    List<Author> findByBooksId(Long id);
}
