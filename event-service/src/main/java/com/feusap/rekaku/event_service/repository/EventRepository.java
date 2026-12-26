package com.feusap.rekaku.event_service.repository;

import com.feusap.rekaku.event_service.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;
@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    @Query(value = "SELECT nextval('event_reference_seq')", nativeQuery = true)
    Long nexReferenceNumber();
}
