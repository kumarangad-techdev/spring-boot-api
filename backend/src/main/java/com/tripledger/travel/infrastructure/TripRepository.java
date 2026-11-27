package com.tripledger.travel.infrastructure;

import com.tripledger.travel.domain.Trip;
import com.tripledger.travel.domain.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByOwnerIdOrderByStartDateDesc(Long ownerId);
    List<Trip> findAllByOrderByStartDateDesc();
    List<Trip> findByStatusOrderByCreatedAtAsc(TripStatus status);
    long countByStatus(TripStatus status);
}
