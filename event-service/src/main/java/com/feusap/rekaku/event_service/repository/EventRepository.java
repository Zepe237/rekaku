package com.feusap.rekaku.event_service.repository;

import com.feusap.rekaku.event_service.domain.Event;
import com.feusap.rekaku.event_service.domain.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    @Query(value = "SELECT nextval('event_reference_seq')", nativeQuery = true)
    Long nextReferenceNumber();
    boolean existsByVenueNameAndCityAndStatusNotAndStartAtBeforeAndEndAtAfter(
            String venueName, String city, EventStatus excludedStatus,
            Instant newEndAt, Instant newStartAt);

    Optional<Event> findByReference(String reference);
    boolean existsByVenueNameAndCityAndStatusNotAndStartAtBeforeAndEndAtAfterAndReferenceNot(
            String venueName, String city, EventStatus excludedStatus,
            Instant newEndAt, Instant newStartAt, String reference);
}
