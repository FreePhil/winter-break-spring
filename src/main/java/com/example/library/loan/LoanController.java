package com.example.library.loan;

import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService service;
    private final LoanRepository loans;
    public LoanController(LoanService service, LoanRepository loans) {
        this.service = service;
        this.loans = loans;
    }

    public record View(Long id, String borrower, Long copyId, LocalDate dueDate, LocalDate returnedAt) {
        static View of(Loan loan) {
            return new View(loan.id, loan.member.username, loan.copy.id, loan.dueDate, loan.returnedAt);
        }
    }

    @PostMapping
    public View borrow(@RequestParam Long copyId, Authentication actor) {
        return View.of(service.borrow(actor.getName(), copyId));
    }

    @GetMapping("/me")
    public List<View> mine(Authentication actor) {
        return loans.findByMemberUsername(actor.getName()).stream().map(View::of).toList();
    }

    @GetMapping
    public List<View> all() { return loans.findAll().stream().map(View::of).toList(); }

    @PutMapping("/{id}/return")
    public void giveBack(@PathVariable Long id, Authentication actor) {
        boolean staff = actor.getAuthorities().stream()
            .anyMatch(a -> Set.of("ROLE_ADMIN", "ROLE_LIBRARIAN").contains(a.getAuthority()));
        service.giveBack(id, actor.getName(), staff);
    }

    @PostMapping("/{id}/renew")
    public View renew(@PathVariable Long id, Authentication actor) {
        return View.of(service.renew(id, actor.getName()));
    }
}
