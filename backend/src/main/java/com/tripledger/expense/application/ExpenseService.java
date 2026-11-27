package com.tripledger.expense.application;

import com.tripledger.audit.application.AuditLogService;
import com.tripledger.expense.api.ExpenseRequest;
import com.tripledger.expense.api.ExpenseView;
import com.tripledger.expense.domain.Expense;
import com.tripledger.expense.domain.ExpenseStatus;
import com.tripledger.expense.infrastructure.ExpenseRepository;
import com.tripledger.identity.application.AccessPolicy;
import com.tripledger.identity.domain.User;
import com.tripledger.shared.application.CurrencyPolicy;
import com.tripledger.shared.dto.DecisionRequest;
import com.tripledger.shared.error.ApiException;
import com.tripledger.travel.domain.Trip;
import com.tripledger.travel.domain.TripStatus;
import com.tripledger.travel.infrastructure.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ExpenseService {
    private final ExpenseRepository expenses;
    private final TripRepository trips;
    private final AccessPolicy accessPolicy;
    private final CurrencyPolicy currencyPolicy;
    private final ExpensePolicyService policy;
    private final AuditLogService audit;

    public ExpenseService(ExpenseRepository expenses, TripRepository trips, AccessPolicy accessPolicy,
                          CurrencyPolicy currencyPolicy, ExpensePolicyService policy, AuditLogService audit) {
        this.expenses = expenses;
        this.trips = trips;
        this.accessPolicy = accessPolicy;
        this.currencyPolicy = currencyPolicy;
        this.policy = policy;
        this.audit = audit;
    }

    public List<ExpenseView> listExpenses(User actor) {
        return (accessPolicy.isManager(actor) ? expenses.findAllByOrderByExpenseDateDesc()
                : expenses.findByOwnerIdOrderByExpenseDateDesc(actor.getId())).stream().map(ExpenseView::from).toList();
    }

    public ExpenseView submitExpense(User actor, ExpenseRequest request) {
        Expense expense = new Expense();
        expense.setOwner(actor);
        if (request.tripId() != null) {
            Trip trip = trips.findById(request.tripId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found."));
            accessPolicy.requireOwnerOrManager(actor, trip.getOwner());
            if (trip.getStatus() != TripStatus.APPROVED) {
                throw new ApiException(HttpStatus.CONFLICT, "Expenses can only be linked to an approved trip.");
            }
            expense.setTrip(trip);
        }
        expense.setCategory(request.category().trim());
        expense.setMerchant(request.merchant().trim());
        expense.setDescription(request.description().trim());
        expense.setExpenseDate(request.expenseDate());
        expense.setAmount(request.amount());
        expense.setCurrency(currencyPolicy.requireInr(request.currency()));
        expense.setReceiptUrl(blankToNull(request.receiptUrl()));
        expense.setPolicyFlag(expense.getAmount().compareTo(policy.limitFor(expense.getCategory())) > 0);
        expense.setStatus(ExpenseStatus.PENDING);
        Expense saved = expenses.save(expense);
        audit.record(actor, "SUBMITTED", "EXPENSE", saved.getId(),
                "Submitted " + saved.getCategory() + " claim for " + money(saved.getAmount()));
        return ExpenseView.from(saved);
    }

    public ExpenseView approveExpense(User actor, Long id, DecisionRequest request) {
        accessPolicy.requireManager(actor);
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.PENDING);
        if (expense.isPolicyFlag() && blankToNull(request == null ? null : request.note()) == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Add an override note to approve this out-of-policy claim.");
        }
        expense.setStatus(ExpenseStatus.APPROVED);
        expense.setDecisionNote(blankToNull(request == null ? null : request.note()));
        audit.record(actor, "APPROVED", "EXPENSE", id,
                "Approved " + money(expense.getAmount()) + " " + expense.getCategory() + " claim");
        return ExpenseView.from(expense);
    }

    public ExpenseView rejectExpense(User actor, Long id, DecisionRequest request) {
        accessPolicy.requireManager(actor);
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.PENDING);
        String note = blankToNull(request == null ? null : request.note());
        if (note == null) throw new ApiException(HttpStatus.BAD_REQUEST, "A reason is required when rejecting an expense.");
        expense.setStatus(ExpenseStatus.REJECTED);
        expense.setDecisionNote(note);
        audit.record(actor, "REJECTED", "EXPENSE", id, "Rejected " + expense.getCategory() + " claim: " + note);
        return ExpenseView.from(expense);
    }

    public ExpenseView reimburseExpense(User actor, Long id) {
        accessPolicy.requireManager(actor);
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.APPROVED);
        expense.setStatus(ExpenseStatus.REIMBURSED);
        audit.record(actor, "REIMBURSED", "EXPENSE", id, "Marked " + money(expense.getAmount()) + " as reimbursed");
        return ExpenseView.from(expense);
    }

    private Expense findExpense(Long id) {
        return expenses.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Expense claim not found."));
    }

    private void requireStatus(Expense expense, ExpenseStatus expected) {
        if (expense.getStatus() != expected) {
            throw new ApiException(HttpStatus.CONFLICT, "This expense is no longer awaiting that action.");
        }
    }

    private String money(BigDecimal amount) {
        return "₹" + amount.stripTrailingZeros().toPlainString();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
