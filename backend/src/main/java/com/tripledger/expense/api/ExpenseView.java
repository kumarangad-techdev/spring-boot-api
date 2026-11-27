package com.tripledger.expense.api;

import com.tripledger.expense.domain.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpenseView(
        Long id, Long ownerId, String ownerName, String department,
        Long tripId, String tripDestination, String category, String merchant,
        String description, LocalDate expenseDate, BigDecimal amount,
        String currency, String receiptUrl, String status, boolean policyFlag,
        String decisionNote, LocalDateTime createdAt
) {
    public static ExpenseView from(Expense expense) {
        return new ExpenseView(expense.getId(), expense.getOwner().getId(), expense.getOwner().getFullName(),
                expense.getOwner().getDepartment(), expense.getTrip() == null ? null : expense.getTrip().getId(),
                expense.getTrip() == null ? "General" : expense.getTrip().getDestination(),
                expense.getCategory(), expense.getMerchant(), expense.getDescription(), expense.getExpenseDate(),
                expense.getAmount(), expense.getCurrency(), expense.getReceiptUrl(), expense.getStatus().name(),
                expense.isPolicyFlag(), expense.getDecisionNote(), expense.getCreatedAt());
    }
}
