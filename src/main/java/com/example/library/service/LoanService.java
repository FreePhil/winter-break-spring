package com.example.library.service;

import com.example.library.entity.BookCopy;
import com.example.library.entity.Loan;
import com.example.library.repository.BookCopyRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.UserRepository;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoanService {
    private final UserRepository users;
    private final BookCopyRepository copies;
    private final LoanRepository loans;
    private final Rules rules;
    private final Clock clock;

    public LoanService(UserRepository users, BookCopyRepository copies, LoanRepository loans, Rules rules, Clock clock) {
        this.users = users;
        this.copies = copies;
        this.loans = loans;
        this.rules = rules;
        this.clock = clock;
    }

    public Loan borrow(String name, Long copyId) {
        var member = users.findLockedByUsername(name).orElseThrow();
        var copy = copies.findLockedById(copyId).orElseThrow();
        var today = LocalDate.now(clock);
        rules.check(member, copy, loans.findByMemberAndReturnedAtIsNull(member), today);
        // TODO record the inventory transition.
        return loans.save(new Loan(member, copy, today, rules.loanDurationDays()));
    }

    public void giveBack(Long id, String actor, boolean staff) {
        var loan = loans.findLockedById(id).orElseThrow();
        if (!staff && !loan.member.username.equals(actor)) throw new SecurityException("Different borrower");
        if (loan.returnedAt != null) throw new IllegalStateException("Already returned");
        loan.returnedAt = LocalDate.now(clock);
        loan.copy.state = BookCopy.State.AVAILABLE;
    }
}
