package com.tripledger.workspace.application;

import com.tripledger.audit.application.AuditLogService;
import com.tripledger.expense.api.ExpenseView;
import com.tripledger.expense.domain.Expense;
import com.tripledger.expense.domain.ExpenseStatus;
import com.tripledger.expense.infrastructure.ExpenseRepository;
import com.tripledger.identity.application.AccessPolicy;
import com.tripledger.identity.domain.User;
import com.tripledger.travel.api.TripView;
import com.tripledger.travel.domain.Trip;
import com.tripledger.travel.domain.TripStatus;
import com.tripledger.travel.infrastructure.TripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkspaceQueryService {
    private final TripRepository trips;
    private final ExpenseRepository expenses;
    private final AccessPolicy accessPolicy;
    private final AuditLogService audit;

    public WorkspaceQueryService(TripRepository trips, ExpenseRepository expenses,
                                 AccessPolicy accessPolicy, AuditLogService audit) {
        this.trips = trips;
        this.expenses = expenses;
        this.accessPolicy = accessPolicy;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(User actor) {
        List<Trip> visibleTrips = visibleTrips(actor);
        List<Expense> visibleExpenses = visibleExpenses(actor);
        LocalDate today = LocalDate.now();
        BigDecimal monthSpend = visibleExpenses.stream()
                .filter(this::isSettled)
                .filter(expense -> YearMonth.from(expense.getExpenseDate()).equals(YearMonth.from(today)))
                .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pendingValue = visibleExpenses.stream().filter(expense -> expense.getStatus() == ExpenseStatus.PENDING)
                .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long pendingTrips = visibleTrips.stream().filter(trip -> trip.getStatus() == TripStatus.PENDING_APPROVAL).count();
        long pendingExpenses = visibleExpenses.stream().filter(expense -> expense.getStatus() == ExpenseStatus.PENDING).count();
        long activeTrips = visibleTrips.stream().filter(trip -> trip.getStatus() == TripStatus.APPROVED)
                .filter(trip -> !trip.getEndDate().isBefore(today)).count();
        List<ExpenseView> recentExpenses = visibleExpenses.stream()
                .sorted(Comparator.comparing(Expense::getCreatedAt).reversed()).limit(5).map(ExpenseView::from).toList();
        List<TripView> upcomingTrips = visibleTrips.stream()
                .filter(trip -> trip.getStatus() == TripStatus.APPROVED || trip.getStatus() == TripStatus.PENDING_APPROVAL)
                .sorted(Comparator.comparing(Trip::getStartDate)).limit(4).map(TripView::from).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("monthSpend", monthSpend);
        result.put("currency", "INR");
        result.put("pendingValue", pendingValue);
        result.put("pendingCount", pendingTrips + pendingExpenses);
        result.put("pendingTrips", pendingTrips);
        result.put("pendingExpenses", pendingExpenses);
        result.put("activeTrips", activeTrips);
        result.put("totalTrips", visibleTrips.size());
        result.put("totalExpenses", visibleExpenses.size());
        result.put("monthlySpend", monthlySpend(visibleExpenses));
        result.put("categorySpend", categorySpend(visibleExpenses));
        result.put("statusCounts", statusCounts(visibleExpenses));
        result.put("upcomingTrips", upcomingTrips);
        result.put("recentExpenses", recentExpenses);
        result.put("activity", audit.recentFor(actor));
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> reports(User actor) {
        List<Expense> visibleExpenses = visibleExpenses(actor);
        List<Trip> visibleTrips = visibleTrips(actor);
        BigDecimal approved = visibleExpenses.stream().filter(this::isSettled)
                .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal awaiting = visibleExpenses.stream().filter(expense -> expense.getStatus() == ExpenseStatus.PENDING)
                .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("currency", "INR");
        result.put("approvedSpend", approved);
        result.put("pendingSpend", awaiting);
        result.put("tripBudget", visibleTrips.stream().filter(trip -> trip.getStatus() == TripStatus.APPROVED)
                .map(Trip::getBudget).reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("monthlySpend", monthlySpend(visibleExpenses));
        result.put("categorySpend", categorySpend(visibleExpenses));
        result.put("departmentSpend", departmentSpend(visibleExpenses));
        result.put("statusCounts", statusCounts(visibleExpenses));
        return result;
    }

    private List<Trip> visibleTrips(User actor) {
        return accessPolicy.isManager(actor) ? trips.findAll() : trips.findByOwnerIdOrderByStartDateDesc(actor.getId());
    }

    private List<Expense> visibleExpenses(User actor) {
        return accessPolicy.isManager(actor) ? expenses.findAll() : expenses.findByOwnerIdOrderByExpenseDateDesc(actor.getId());
    }

    private List<Map<String, Object>> monthlySpend(List<Expense> data) {
        YearMonth current = YearMonth.now();
        List<Map<String, Object>> result = new ArrayList<>();
        for (int offset = 5; offset >= 0; offset--) {
            YearMonth month = current.minusMonths(offset);
            BigDecimal amount = data.stream().filter(this::isSettled)
                    .filter(expense -> YearMonth.from(expense.getExpenseDate()).equals(month))
                    .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(Map.of("label", month.getMonth().name().substring(0, 3), "month", month.toString(), "amount", amount));
        }
        return result;
    }

    private List<Map<String, Object>> categorySpend(List<Expense> data) {
        return data.stream().filter(this::isSettled)
                .collect(Collectors.groupingBy(Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)))
                .entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(entry -> Map.<String, Object>of("category", entry.getKey(), "amount", entry.getValue())).toList();
    }

    private List<Map<String, Object>> departmentSpend(List<Expense> data) {
        return data.stream().filter(this::isSettled)
                .collect(Collectors.groupingBy(expense -> expense.getOwner().getDepartment(),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)))
                .entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(entry -> Map.<String, Object>of("department", entry.getKey(), "amount", entry.getValue())).toList();
    }

    private Map<String, Long> statusCounts(List<Expense> data) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (ExpenseStatus status : ExpenseStatus.values()) {
            result.put(status.name(), data.stream().filter(expense -> expense.getStatus() == status).count());
        }
        return result;
    }

    private boolean isSettled(Expense expense) {
        return expense.getStatus() == ExpenseStatus.APPROVED || expense.getStatus() == ExpenseStatus.REIMBURSED;
    }
}
