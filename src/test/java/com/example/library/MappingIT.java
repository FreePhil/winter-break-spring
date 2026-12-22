package com.example.library;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.BookCopy;
import com.example.library.entity.Loan;
import com.example.library.entity.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import jakarta.persistence.EntityManager;
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MappingIT extends Database {
    @Autowired EntityManager em;
    @Autowired BookRepository books;

    @Test void searchesIgnoringCase() {
        books.save(new Book("isbn1", "Dune"));
        assertEquals(1, books.findByTitleContainingIgnoreCase("DU", org.springframework.data.domain.PageRequest.of(0,10)).size());
    }

    @Test void sharesAuthorsWithoutDeletingThem() {
        var dune = books.save(new Book("isbn2", "Dune"));
        var next = books.save(new Book("isbn3", "Messiah"));
        var frank = new Author("Frank");
        em.persist(frank);
        dune.authors.add(frank);
        next.authors.add(frank);
        for (String name : List.of("A", "B")) {
            var collaborator = new Author(name);
            em.persist(collaborator);
            dune.authors.add(collaborator);
        }
        em.persist(new BookCopy(dune, "copy1"));
        em.flush();
        em.clear();
        var loaded = books.findById(dune.id).orElseThrow();
        assertEquals(3, loaded.authors.size());
        assertEquals(1, loaded.copies.size());
        loaded.authors.removeIf(a -> a.id.equals(frank.id));
        em.flush();
        em.clear();
        assertEquals(1, em.find(Author.class, frank.id).books.size());
    }

    @Test void preservesHistory(@Autowired LoanRepository loans) {
        var copy = new BookCopy(books.save(new Book("isbn4", "Emma")), "copy2");
        var member = new User("alice", "unused", "STUDENT");
        em.persist(member);
        em.persist(copy);
        var loan = loans.save(new Loan(member, copy, LocalDate.now(), 14));
        loan.returnedAt = LocalDate.now();
        em.flush();
        em.clear();
        assertEquals(1, loans.findByMemberUsername("alice").size());
        assertTrue(loans.findByMemberAndReturnedAtIsNull(member).isEmpty());
    }

    @Test void rejectsDuplicateIsbn() {
        books.saveAndFlush(new Book("same", "A"));
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
            () -> books.saveAndFlush(new Book("same", "B")));
    }
}
