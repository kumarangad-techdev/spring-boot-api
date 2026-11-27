package com.tripledger.expense.api;

import com.tripledger.shared.dto.DecisionRequest;
import com.tripledger.expense.api.ExpenseRequest;
import com.tripledger.expense.api.ExpenseView;
import com.tripledger.expense.application.ExpenseService;
import com.tripledger.identity.application.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService service;
    private final CurrentUserService currentUser;
    public ExpenseController(ExpenseService service, CurrentUserService currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<ExpenseView> list(Authentication authentication) {
        return service.listExpenses(currentUser.requireUser(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseView create(Authentication authentication, @Valid @RequestBody ExpenseRequest request) {
        return service.submitExpense(currentUser.requireUser(authentication), request);
    }

    @PostMapping("/{id}/approve")
    public ExpenseView approve(Authentication authentication, @PathVariable Long id,
                               @Valid @RequestBody(required = false) DecisionRequest request) {
        return service.approveExpense(currentUser.requireUser(authentication), id, request);
    }

    @PostMapping("/{id}/reject")
    public ExpenseView reject(Authentication authentication, @PathVariable Long id, @Valid @RequestBody DecisionRequest request) {
        return service.rejectExpense(currentUser.requireUser(authentication), id, request);
    }

    @PostMapping("/{id}/reimburse")
    public ExpenseView reimburse(Authentication authentication, @PathVariable Long id) {
        return service.reimburseExpense(currentUser.requireUser(authentication), id);
    }
}
