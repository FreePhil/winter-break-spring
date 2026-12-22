package com.example.library;

import com.example.library.book.Book;
import com.example.library.inventory.BookCopy;
import com.example.library.loan.Loan;
import com.example.library.loan.Rules;
import com.example.library.user.User;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RulesTest {
    final Rules rules = new Rules(5, 14, true, 7);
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

    @Test void extendsOriginalDeadlineOnlyOnce() {
        rules.renew(loan, today);
        assertEquals(today.plusDays(21), loan.dueDate);
        assertThrows(IllegalStateException.class, () -> rules.renew(loan, today));
    }

    @Test void rejectsLateAndClosedLoans() {
        assertThrows(IllegalStateException.class, () -> rules.renew(loan, today.plusDays(15)));
        loan.returnedAt = today;
        assertThrows(IllegalStateException.class, () -> rules.renew(loan, today));
    }
}
