package com.feusap.rekaku.event_service.service;

import com.feusap.rekaku.event_service.domain.Event;
import com.feusap.rekaku.event_service.domain.EventStatus;
import com.feusap.rekaku.event_service.domain.Seat;
import com.feusap.rekaku.event_service.dto.EventRequest;
import com.feusap.rekaku.event_service.dto.EventResponse;
import com.feusap.rekaku.event_service.dto.SectionRequest;
import com.feusap.rekaku.event_service.dto.UpdateEventRequest;
import com.feusap.rekaku.event_service.exception.EventNotFoundException;
import com.feusap.rekaku.event_service.exception.EventNotUpdatableException;
import com.feusap.rekaku.event_service.exception.UnDeletedEventException;
import com.feusap.rekaku.event_service.exception.VenueAlreadyBookedException;
import com.feusap.rekaku.event_service.mapper.EventMapper;
import com.feusap.rekaku.event_service.repository.EventRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@AllArgsConstructor
public class EventService {
    public static final String EVENT_CACHE = "events";
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    @Transactional
    public EventResponse createEvent(EventRequest eventRequest){

        Instant endAt = eventRequest.startAt().plus(eventRequest.durationMinutes(), ChronoUnit.MINUTES);
        if(eventRepository.existsByVenueNameAndCityAndStatusNotAndStartAtBeforeAndEndAtAfter(
            eventRequest.venueName(), eventRequest.city(), EventStatus.CANCELLED, endAt, eventRequest.startAt()
        )){
            throw new VenueAlreadyBookedException(eventRequest.venueName(), eventRequest.city(), eventRequest.startAt(), endAt);
        }
        Event event = eventMapper.toEntity(eventRequest);
        event.setCreatedAt(Instant.now());
        event.setStatus(EventStatus.DRAFT);
        event.setEndAt(endAt);
        long number = eventRepository.nextReferenceNumber();
        event.setReference(String.format("EV-%d-%06d", event.getStartAt().atZone(ZoneOffset.UTC).getYear(), number));
        for (SectionRequest section : eventRequest.sections()) {
            for (int rowIndex = 0; rowIndex < section.rows(); rowIndex++) {
                String rowLetter = String.valueOf((char) ('A' + rowIndex));   // 0 → "A", 1 → "B", …
                for (int seatNumber = 1; seatNumber <= section.seatsPerRow(); seatNumber++) {
                    event.addSeat(new Seat(section.name(), rowLetter, seatNumber, section.price()));
                }
            }
        }
        Event eventCreated = eventRepository.save(event);
        return eventMapper.toResponse(eventCreated);

    }

    @Transactional(readOnly = true)
    @Cacheable(value = EVENT_CACHE, key = "#reference")
    public EventResponse findByReference(String reference){
        Optional<Event> event = eventRepository.findByReference(reference);
        if(event.isEmpty()){
            throw new EventNotFoundException(reference);
        }
        return eventMapper.toResponse(event.get());
    }

    @Transactional
    @CacheEvict(value = EVENT_CACHE, key = "#reference")
    public EventResponse updateEvent(String reference, UpdateEventRequest request) {
        Event event = eventRepository.findByReference(reference)
                .orElseThrow(() -> new EventNotFoundException(reference));

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new EventNotUpdatableException(reference, event.getStatus());
        }

        Instant endAt = request.startAt().plus(request.durationMinutes(), ChronoUnit.MINUTES);

        boolean venueTaken = eventRepository
                .existsByVenueNameAndCityAndStatusNotAndStartAtBeforeAndEndAtAfterAndReferenceNot(
                        request.venueName(), request.city(), EventStatus.CANCELLED,
                        endAt, request.startAt(), reference);
        if (venueTaken) {
            throw new VenueAlreadyBookedException(request.venueName(), request.city(), request.startAt(), endAt);
        }

        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setCategory(request.category());
        event.setVenueName(request.venueName());
        event.setCity(request.city());
        event.setStartAt(request.startAt());
        event.setDurationMinutes(request.durationMinutes());
        event.setEndAt(endAt);

        // No save(): the entity is managed, Hibernate sends the UPDATE at commit (dirty checking).
        return eventMapper.toResponse(event);
    }
    @CacheEvict(value = EVENT_CACHE, key = "#reference")
    @Transactional
    public EventResponse deleteEvent(String reference) {
        Optional<Event> eventToDelete = eventRepository.findByReference(reference);
        if (eventToDelete.isEmpty()) {
            throw new EventNotFoundException(reference);
        }
        Event event = eventToDelete.get();
        if(!event.getStatus().equals(EventStatus.DRAFT)){
            throw new UnDeletedEventException(reference, event.getStatus());
        }
        event.setDeletedAt(Instant.now());
        return eventMapper.toResponse(event);
    }
}
