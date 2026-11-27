package com.tripledger.travel.api;

import com.tripledger.shared.dto.DecisionRequest;
import com.tripledger.identity.application.CurrentUserService;
import com.tripledger.identity.domain.User;
import com.tripledger.travel.application.TravelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {
    private final TravelService service;
    private final CurrentUserService currentUser;
    public TripController(TravelService service, CurrentUserService currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<TripView> list(Authentication authentication) {
        return service.listTrips(currentUser.requireUser(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TripView create(Authentication authentication, @Valid @RequestBody TripRequest request) {
        return service.requestTrip(currentUser.requireUser(authentication), request);
    }

    @PostMapping("/{id}/approve")
    public TripView approve(Authentication authentication, @PathVariable Long id) {
        return service.approveTrip(currentUser.requireUser(authentication), id);
    }

    @PostMapping("/{id}/reject")
    public TripView reject(Authentication authentication, @PathVariable Long id,
                           @Valid @RequestBody DecisionRequest request) {
        return service.rejectTrip(currentUser.requireUser(authentication), id, request);
    }

    @PostMapping("/{id}/cancel")
    public TripView cancel(Authentication authentication, @PathVariable Long id) {
        return service.cancelTrip(currentUser.requireUser(authentication), id);
    }

    @PostMapping("/{id}/complete")
    public TripView complete(Authentication authentication, @PathVariable Long id) {
        return service.completeTrip(currentUser.requireUser(authentication), id);
    }
}
