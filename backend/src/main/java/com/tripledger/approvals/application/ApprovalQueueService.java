package com.tripledger.approvals.application;

import com.tripledger.expense.api.ExpenseView;
import com.tripledger.expense.domain.ExpenseStatus;
import com.tripledger.expense.infrastructure.ExpenseRepository;
import com.tripledger.identity.application.AccessPolicy;
import com.tripledger.identity.domain.User;
import com.tripledger.shared.error.ApiException;
import com.tripledger.travel.api.TripView;
import com.tripledger.travel.domain.TripStatus;
import com.tripledger.travel.infrastructure.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class ApprovalQueueService {
    private final TripRepository trips;
    private final ExpenseRepository expenses;
    private final AccessPolicy accessPolicy;

    public ApprovalQueueService(TripRepository trips, ExpenseRepository expenses, AccessPolicy accessPolicy) {
        this.trips = trips;
        this.expenses = expenses;
        this.accessPolicy = accessPolicy;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> pendingFor(User actor) {
        if (!accessPolicy.isManager(actor)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This action requires a manager or admin account.");
        }
        List<TripView> tripQueue = trips.findByStatusOrderByCreatedAtAsc(TripStatus.PENDING_APPROVAL)
                .stream().map(TripView::from).toList();
        List<ExpenseView> expenseQueue = expenses.findByStatusOrderByCreatedAtAsc(ExpenseStatus.PENDING)
                .stream().map(ExpenseView::from).toList();
        return Map.of("trips", tripQueue, "expenses", expenseQueue, "count", tripQueue.size() + expenseQueue.size());
    }
}
