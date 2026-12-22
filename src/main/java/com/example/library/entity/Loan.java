package com.example.library.entity;

import java.time.*;

import jakarta.persistence.*;
@Entity
@Table(name = "loans")
public class Loan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    // TODO Map the borrower relationship.
    @JoinColumn(name = "member_id")
    public User member;
    @ManyToOne(optional = false)
    public BookCopy copy;
    public LocalDate borrowedAt;
    public LocalDate dueDate;
    public LocalDate returnedAt;

    protected Loan() {}
    public Loan(User member, BookCopy copy, LocalDate today, int days) {
        this.member = member;
        this.copy = copy;
        borrowedAt = today;
        dueDate = today.plusDays(days);
    }

}
