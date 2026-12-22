package com.example.library;

import com.example.library.entity.Book;
import com.example.library.entity.BookCopy;
import com.example.library.entity.Loan;
import com.example.library.entity.User;
import com.example.library.service.Rules;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RulesTest {
    final Rules rules = new Rules(5, 14, true);
    final LocalDate today = LocalDate.of(2026, 1, 1);
    final User member = new User("sam", "unused", "STUDENT");
    final BookCopy copy = new BookCopy(new Book("1", "Emma"), "A");
    final Loan loan = new Loan(member, copy, today, 14);

    @Test void enforcesLimit() {
        assertThrows(IllegalStateException.class, () -> rules.check(member, copy, Collections.nCopies(5, loan), today));
        assertDoesNotThrow(() -> rules.check(member, copy, List.of(), today));
    }

    @Test void checksEligibility() {
        copy.book.id = 1L;
        assertThrows(IllegalStateException.class, () -> rules.check(member, copy, List.of(loan), today));
        Book other = new Book("2", "Dune");
        other.id = 2L;
        var second = new BookCopy(other, "B");
        assertDoesNotThrow(() -> rules.check(member, second, List.of(loan), today.plusDays(14)));
        assertThrows(IllegalStateException.class, () -> rules.check(member, second, List.of(loan), today.plusDays(15)));
        member.enabled = false;
        assertThrows(IllegalStateException.class, () -> rules.check(member, copy, List.of(), today));
    }
}
