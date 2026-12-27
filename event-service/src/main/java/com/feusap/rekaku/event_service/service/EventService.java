package com.feusap.rekaku.event_service.service;

import com.feusap.rekaku.event_service.domain.Event;
import com.feusap.rekaku.event_service.domain.EventStatus;
import com.feusap.rekaku.event_service.domain.Seat;
import com.feusap.rekaku.event_service.dto.EventRequest;
import com.feusap.rekaku.event_service.dto.EventResponse;
import com.feusap.rekaku.event_service.dto.SectionRequest;
import com.feusap.rekaku.event_service.exception.MethodArgumentNotValidException;
import com.feusap.rekaku.event_service.exception.VenueAlreadyBookedException;
import com.feusap.rekaku.event_service.mapper.EventMapper;
import com.feusap.rekaku.event_service.repository.EventRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Year;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@AllArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    public EventResponse createEvent(EventRequest eventRequest){

        if(eventRequest.title().isEmpty()){
            throw new MethodArgumentNotValidException(eventRequest.description());
        }
        Instant endAt = eventRequest.startAt().plus(eventRequest.durationMinutes(), ChronoUnit.MINUTES);
        if(eventRepository.existsByVenueNameAndCityAndStatusNotAndStartAtBeforeAndEndAtAfter(
            eventRequest.venueName(), eventRequest.city(), EventStatus.CANCELLED, endAt, eventRequest.startAt()
        )){
            throw new VenueAlreadyBookedException(eventRequest.venueName(), eventRequest.city(), eventRequest.startAt(), endAt);
        }
        Event event = eventMapper.toEntity(eventRequest);
        event.setCreatedAt(Instant.now());
        event.setStatus(EventStatus.DRAFT);
        event.setId(UUID.randomUUID());
        event.setEndAt(endAt);
        long number = eventRepository.nexReferenceNumber();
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
}
