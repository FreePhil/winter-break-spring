package com.example.library.loan;

import com.example.library.inventory.BookCopy;
import com.example.library.user.User;
import java.time.*;
import java.util.*;

import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties("library.borrowing")
public record Rules(int maxActiveLoans, int loanDurationDays, boolean blockOnOverdue, int renewalDays) {
    public void check(User member, BookCopy copy, List<Loan> active, LocalDate today) {
        if (!member.enabled || !"STUDENT".equals(member.role)) throw new IllegalStateException("Inactive or invalid borrower");
        if (copy.state != BookCopy.State.AVAILABLE) throw new IllegalStateException("Unavailable");
        if (active.size() >= maxActiveLoans) throw new IllegalStateException("Limit reached");
        for (Loan loan : active) {
            if (loan.copy.book.id.equals(copy.book.id)) throw new IllegalStateException("Already borrowed");
            if (blockOnOverdue && loan.dueDate.isBefore(today)) throw new IllegalStateException("Overdue");
        }
    }

    public void renew(Loan loan, LocalDate today) {
        if (loan.returnedAt != null || loan.renewals != 0 || loan.dueDate.isBefore(today))
            throw new IllegalStateException("Cannot renew");
        loan.dueDate = loan.dueDate.plusDays(renewalDays);
        loan.renewals++;
    }
}
