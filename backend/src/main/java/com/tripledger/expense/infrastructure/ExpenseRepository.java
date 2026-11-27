package com.tripledger.expense.infrastructure;

import com.tripledger.expense.domain.Expense;
import com.tripledger.expense.domain.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByOwnerIdOrderByExpenseDateDesc(Long ownerId);
    List<Expense> findAllByOrderByExpenseDateDesc();
    List<Expense> findByStatusOrderByCreatedAtAsc(ExpenseStatus status);
    long countByStatus(ExpenseStatus status);
}
