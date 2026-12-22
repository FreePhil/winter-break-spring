package com.example.library;

import com.example.library.entity.Book;
import com.example.library.entity.BookCopy;
import com.example.library.entity.User;
import com.example.library.repository.BookCopyRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.UserRepository;
import com.example.library.service.LoanService;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.test.context.SpringBootTest;
import java.util.concurrent.*;
@SpringBootTest
class LoanIT extends Database {
    @Autowired BookRepository books;
    @Autowired UserRepository users;
    @Autowired BookCopyRepository copies;
    @Autowired LoanService service;
    @Autowired LoanRepository loans;

    @Test void onlyOneBorrowerWins() throws Exception {
        var book = books.save(new Book("race", "Race"));
        var copy = copies.save(new BookCopy(book, "race"));
        var gate = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (String name : List.of("one", "two")) {
                users.save(new User(name, "unused", "STUDENT"));
                results.add(pool.submit(() -> {
                    gate.await();
                    try {
                        service.borrow(name, copy.id);
                        return true;
                    } catch (IllegalStateException unavailable) {
                        assertEquals("Unavailable", unavailable.getMessage());
                        return false;
                    }
                }));
            }
            gate.countDown();
            assertNotEquals(results.getFirst().get(), results.getLast().get());
        }
    }

    @Test void failureRollsBack(@Autowired org.springframework.transaction.PlatformTransactionManager manager) {
        var copy = copies.save(new BookCopy(books.save(new Book("rollback", "Rollback")), "rollback"));
        users.save(new User("rollback", "unused", "STUDENT"));
        var tx = new org.springframework.transaction.support.TransactionTemplate(manager);
        assertThrows(IllegalArgumentException.class, () -> tx.executeWithoutResult(status -> {
            service.borrow("rollback", copy.id);
            throw new IllegalArgumentException("simulate failure");
        }));
        assertTrue(loans.findByMemberUsername("rollback").isEmpty());
        assertEquals(BookCopy.State.AVAILABLE, copies.findById(copy.id).orElseThrow().state);
    }
}
