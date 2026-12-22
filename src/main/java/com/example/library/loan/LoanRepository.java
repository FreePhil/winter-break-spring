package com.example.library.loan;

import com.example.library.user.User;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberUsername(String username);
    List<Loan> findByMemberAndReturnedAtIsNull(User member);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Loan> findLockedById(Long id);
}
