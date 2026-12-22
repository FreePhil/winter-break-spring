package com.example.library.repository;

import com.example.library.entity.BookCopy;

import org.springframework.data.jpa.repository.JpaRepository;
public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

}
