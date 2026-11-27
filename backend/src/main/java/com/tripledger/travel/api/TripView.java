package com.tripledger.travel.api;

import com.tripledger.travel.domain.Trip;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TripView(
        Long id, Long ownerId, String ownerName, String department,
        String origin, String destination, String purpose,
        LocalDate startDate, LocalDate endDate, BigDecimal budget,
        String currency, String status, String decisionNote, LocalDateTime createdAt
) {
    public static TripView from(Trip trip) {
        return new TripView(trip.getId(), trip.getOwner().getId(), trip.getOwner().getFullName(),
                trip.getOwner().getDepartment(), trip.getOrigin(), trip.getDestination(), trip.getPurpose(),
                trip.getStartDate(), trip.getEndDate(), trip.getBudget(), trip.getCurrency(),
                trip.getStatus().name(), trip.getDecisionNote(), trip.getCreatedAt());
    }
}
