package com.tripledger.travel.application;

import com.tripledger.audit.application.AuditLogService;
import com.tripledger.identity.application.AccessPolicy;
import com.tripledger.identity.domain.User;
import com.tripledger.shared.application.CurrencyPolicy;
import com.tripledger.shared.dto.DecisionRequest;
import com.tripledger.shared.error.ApiException;
import com.tripledger.travel.api.TripRequest;
import com.tripledger.travel.api.TripView;
import com.tripledger.travel.domain.Trip;
import com.tripledger.travel.domain.TripStatus;
import com.tripledger.travel.infrastructure.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class TravelService {
    private final TripRepository trips;
    private final AccessPolicy accessPolicy;
    private final CurrencyPolicy currencyPolicy;
    private final AuditLogService audit;

    public TravelService(TripRepository trips, AccessPolicy accessPolicy,
                         CurrencyPolicy currencyPolicy, AuditLogService audit) {
        this.trips = trips;
        this.accessPolicy = accessPolicy;
        this.currencyPolicy = currencyPolicy;
        this.audit = audit;
    }

    public List<TripView> listTrips(User actor) {
        return (accessPolicy.isManager(actor) ? trips.findAllByOrderByStartDateDesc()
                : trips.findByOwnerIdOrderByStartDateDesc(actor.getId())).stream().map(TripView::from).toList();
    }

    public TripView requestTrip(User actor, TripRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End date must be on or after the start date.");
        }
        Trip trip = new Trip();
        trip.setOwner(actor);
        trip.setOrigin(request.origin().trim());
        trip.setDestination(request.destination().trim());
        trip.setPurpose(request.purpose().trim());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());
        trip.setBudget(request.budget());
        trip.setCurrency(currencyPolicy.requireInr(request.currency()));
        trip.setStatus(TripStatus.PENDING_APPROVAL);
        Trip saved = trips.save(trip);
        audit.record(actor, "SUBMITTED", "TRIP", saved.getId(), "Requested a trip to " + saved.getDestination());
        return TripView.from(saved);
    }

    public TripView approveTrip(User actor, Long id) {
        accessPolicy.requireManager(actor);
        Trip trip = findTrip(id);
        requireStatus(trip, TripStatus.PENDING_APPROVAL);
        trip.setStatus(TripStatus.APPROVED);
        trip.setDecisionNote(null);
        audit.record(actor, "APPROVED", "TRIP", id, "Approved " + trip.getDestination() + " trip for " + trip.getOwner().getFullName());
        return TripView.from(trip);
    }

    public TripView rejectTrip(User actor, Long id, DecisionRequest request) {
        accessPolicy.requireManager(actor);
        Trip trip = findTrip(id);
        requireStatus(trip, TripStatus.PENDING_APPROVAL);
        String note = requiredNote(request, "A reason is required when rejecting a trip.");
        trip.setStatus(TripStatus.REJECTED);
        trip.setDecisionNote(note);
        audit.record(actor, "REJECTED", "TRIP", id, "Rejected " + trip.getDestination() + " trip: " + note);
        return TripView.from(trip);
    }

    public TripView cancelTrip(User actor, Long id) {
        Trip trip = findTrip(id);
        accessPolicy.requireOwnerOrManager(actor, trip.getOwner());
        if (trip.getStatus() != TripStatus.PENDING_APPROVAL && trip.getStatus() != TripStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only pending or approved trips can be cancelled.");
        }
        trip.setStatus(TripStatus.CANCELLED);
        audit.record(actor, "CANCELLED", "TRIP", id, "Cancelled trip to " + trip.getDestination());
        return TripView.from(trip);
    }

    public TripView completeTrip(User actor, Long id) {
        Trip trip = findTrip(id);
        accessPolicy.requireOwnerOrManager(actor, trip.getOwner());
        requireStatus(trip, TripStatus.APPROVED);
        trip.setStatus(TripStatus.COMPLETED);
        audit.record(actor, "COMPLETED", "TRIP", id, "Marked " + trip.getDestination() + " trip complete");
        return TripView.from(trip);
    }

    private Trip findTrip(Long id) {
        return trips.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found."));
    }

    private void requireStatus(Trip trip, TripStatus expected) {
        if (trip.getStatus() != expected) {
            throw new ApiException(HttpStatus.CONFLICT, "This trip is no longer awaiting that action.");
        }
    }

    private String requiredNote(DecisionRequest request, String message) {
        String note = request == null ? null : request.note();
        if (note == null || note.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, message);
        return note.trim();
    }
}
