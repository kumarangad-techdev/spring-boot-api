package com.tripledger.platform.config;

import com.tripledger.audit.domain.AuditEvent;
import com.tripledger.audit.infrastructure.AuditEventRepository;
import com.tripledger.expense.domain.Expense;
import com.tripledger.expense.domain.ExpenseStatus;
import com.tripledger.expense.infrastructure.ExpenseRepository;
import com.tripledger.identity.domain.User;
import com.tripledger.identity.infrastructure.UserRepository;
import com.tripledger.travel.domain.Trip;
import com.tripledger.travel.domain.TripStatus;
import com.tripledger.travel.infrastructure.TripRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@Profile("seed-demo")
public class DemoDataConfig {
    @Bean
    ApplicationRunner demoData(UserRepository users, TripRepository trips, ExpenseRepository expenses,
                               AuditEventRepository audit, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            User admin = user(users, encoder, "alex@tripledger.io", "Alex Morgan", "Operations", "ADMIN");
            User aarav = user(users, encoder, "aarav@tripledger.io", "Aarav Mehta", "Sales", "EMPLOYEE");
            User simran = user(users, encoder, "simran@tripledger.io", "Simran Kaur", "Design", "EMPLOYEE");
            LocalDate today = LocalDate.now();

            Trip mumbai = trip(trips, aarav, "Bengaluru", "Mumbai", "Enterprise client summit", today.plusDays(8), today.plusDays(10), "42000", TripStatus.APPROVED);
            Trip hyderabad = trip(trips, aarav, "Bengaluru", "Hyderabad", "Product partnership workshop", today.plusDays(18), today.plusDays(20), "28500", TripStatus.PENDING_APPROVAL);
            Trip delhi = trip(trips, simran, "Mumbai", "New Delhi", "Q4 brand campaign review", today.minusDays(38), today.minusDays(35), "36000", TripStatus.COMPLETED);
            trip(trips, simran, "Mumbai", "Goa", "Design leadership offsite", today.plusDays(5), today.plusDays(7), "24000", TripStatus.PENDING_APPROVAL);

            expense(expenses, aarav, mumbai, "Lodging", "The Westin Mumbai", "Two nights for client summit", today.minusDays(2), "18750", ExpenseStatus.APPROVED, "https://example.com/receipt/hotel-001", false);
            expense(expenses, aarav, mumbai, "Airfare", "IndiGo", "Return flight Bengaluru to Mumbai", today.minusDays(3), "12480", ExpenseStatus.PENDING, "https://example.com/receipt/flight-002", false);
            expense(expenses, simran, delhi, "Meals", "Indian Accent", "Team dinner after campaign review", today.minusDays(36), "6800", ExpenseStatus.PENDING, "https://example.com/receipt/dinner-003", true);
            expense(expenses, aarav, mumbai, "Local transport", "Uber", "Airport and client transfers", today.minusDays(1), "1850", ExpenseStatus.REIMBURSED, null, false);
            expense(expenses, simran, delhi, "Lodging", "The Lodhi", "Two-night stay for campaign review", today.minusDays(37), "22300", ExpenseStatus.APPROVED, null, false);

            event(audit, admin, "APPROVED", "TRIP", mumbai.getId(), "Approved Mumbai client summit for Aarav Mehta");
            event(audit, aarav, "SUBMITTED", "EXPENSE", 1L, "Submitted lodging receipt for Mumbai client summit");
            event(audit, simran, "SUBMITTED", "TRIP", 4L, "Requested a trip to Goa");
            event(audit, admin, "REIMBURSED", "EXPENSE", 4L, "Reimbursed local transport expense");
        };
    }

    private User user(UserRepository users, PasswordEncoder encoder, String email, String name, String department, String role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode("Travel@123"));
        user.setFullName(name);
        user.setDepartment(department);
        user.setRole(role);
        return users.save(user);
    }

    private Trip trip(TripRepository repository, User owner, String origin, String destination,
                      String purpose, LocalDate start, LocalDate end, String budget, TripStatus status) {
        Trip trip = new Trip();
        trip.setOwner(owner);
        trip.setOrigin(origin);
        trip.setDestination(destination);
        trip.setPurpose(purpose);
        trip.setStartDate(start);
        trip.setEndDate(end);
        trip.setBudget(new BigDecimal(budget));
        trip.setCurrency("INR");
        trip.setStatus(status);
        return repository.save(trip);
    }

    private Expense expense(ExpenseRepository repository, User owner, Trip trip, String category, String merchant,
                            String description, LocalDate date, String amount, ExpenseStatus status,
                            String receiptUrl, boolean policyFlag) {
        Expense expense = new Expense();
        expense.setOwner(owner);
        expense.setTrip(trip);
        expense.setCategory(category);
        expense.setMerchant(merchant);
        expense.setDescription(description);
        expense.setExpenseDate(date);
        expense.setAmount(new BigDecimal(amount));
        expense.setCurrency("INR");
        expense.setStatus(status);
        expense.setReceiptUrl(receiptUrl);
        expense.setPolicyFlag(policyFlag);
        return repository.save(expense);
    }

    private void event(AuditEventRepository repository, User actor, String action,
                       String type, Long entityId, String message) {
        AuditEvent event = new AuditEvent();
        event.setActorId(actor.getId());
        event.setActorName(actor.getFullName());
        event.setAction(action);
        event.setEntityType(type);
        event.setEntityId(entityId);
        event.setMessage(message);
        repository.save(event);
    }
}
