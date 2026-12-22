package com.example.library.repository;

import com.example.library.entity.BookCopy;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<BookCopy> findLockedById(Long id);
}
