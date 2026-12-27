package com.feusap.rekaku.event_service.mapper;

import com.feusap.rekaku.event_service.domain.Event;
import com.feusap.rekaku.event_service.domain.Seat;
import com.feusap.rekaku.event_service.dto.EventRequest;
import com.feusap.rekaku.event_service.dto.EventResponse;
import com.feusap.rekaku.event_service.dto.SeatResponse;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    /** Copie les champs saisis par le client. Les places, la référence, le statut et createdAt sont gérés par le service. */
    public Event toEntity(EventRequest request) {
        Event event = new Event();
        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setCategory(request.category());
        event.setVenueName(request.venueName());
        event.setCity(request.city());
        event.setStartAt(request.startAt());
        event.setDurationMinutes(request.durationMinutes());
        return event;
    }

    public EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getReference(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getVenueName(),
                event.getCity(),
                event.getStartAt(),
                event.getEndAt(),
                event.getDurationMinutes(),
                event.getStatus(),
                event.getCreatedAt(),
                event.getSeats().stream().map(this::toSeatResponse).toList()
        );
    }

    private SeatResponse toSeatResponse(Seat seat) {
        return new SeatResponse(seat.getSection(), seat.getRow(), seat.getNumber(), seat.getPrice());
    }
}