package com.feusap.rekaku.event_service.service;

import com.feusap.rekaku.event_service.domain.Event;
import com.feusap.rekaku.event_service.domain.EventStatus;
import com.feusap.rekaku.event_service.domain.Seat;
import com.feusap.rekaku.event_service.dto.EventRequest;
import com.feusap.rekaku.event_service.dto.EventResponse;
import com.feusap.rekaku.event_service.dto.SectionRequest;
import com.feusap.rekaku.event_service.exception.EventNotFoundException;
import com.feusap.rekaku.event_service.exception.VenueAlreadyBookedException;
import com.feusap.rekaku.event_service.mapper.EventMapper;
import com.feusap.rekaku.event_service.repository.EventRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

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
    public List<EventResponse>findAll(){
        List<Event> events = eventRepository.findAll();
        return events.stream()
                .map(eventMapper::toResponse)
                .toList();
    }
    @Cacheable(value = EVENT_CACHE, key = "#event.reference()")
    public EventResponse findByRefence(String reference){
        Optional<Event> event = eventRepository.findByReference(reference);
        if(event.isEmpty()){
            throw new EventNotFoundException(reference);
        }
        return eventMapper.toResponse(event.get());
    }
    @Cacheable(value = EVENT_CACHE, key = "#event.id()")
    public EventResponse findById(UUID id){
        Optional<Event> event = eventRepository.findById(id);
        if(event.isEmpty()){
            throw new EventNotFoundException(id);
        }
        return eventMapper.toResponse(event.get());
    }
    @Cacheable(value = EVENT_CACHE, key = "#event.title()")
    public EventResponse findByTitle(String title){
        Optional<Event> event = eventRepository.findByTitle(title);
        if(event.isEmpty()){
            throw new EventNotFoundException(title);
        }
        return eventMapper.toResponse(event.get());
    }
}
