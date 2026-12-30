package com.feusap.rekaku.event_service.service;

import com.feusap.rekaku.event_service.domain.Event;
import com.feusap.rekaku.event_service.domain.EventCategory;
import com.feusap.rekaku.event_service.domain.EventStatus;
import com.feusap.rekaku.event_service.dto.*;
import com.feusap.rekaku.event_service.exception.EventNotFoundException;
import com.feusap.rekaku.event_service.exception.VenueAlreadyBookedException;
import com.feusap.rekaku.event_service.mapper.EventMapper;
import com.feusap.rekaku.event_service.repository.EventRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;
    @Spy
    private EventMapper eventMapper = new EventMapper();
    @InjectMocks
    private EventService eventService;

    private EventRequest aRequest() {
        return new EventRequest(
                "Live sur les microservices",
                """
            Dans ce live, je montre comment concevoir de A à Z une architecture distribuée multiservice :
            - rendre les services idempotents ;
            - implémenter une saga orchestrée ;
            - mettre en place un cache distribué avec Redis ;
            - choisir entre communication synchrone et asynchrone entre les services ;
            - protéger l'appelant avec un circuit breaker, et l'appelé avec du rate limiting ;
            - implémenter un serveur MCP ;
            - et enfin, déployer le tout sur Kubernetes avec kind.
            """,
                EventCategory.OTHER,
                "Accor Arena",
                "Paris",
                Instant.now().plus(30, ChronoUnit.DAYS),
                240,
                List.of(
                        new SectionRequest("Fosse", 10, 20, new BigDecimal("49.99")),
                        new SectionRequest("Balcon", 5, 15, new BigDecimal("29.99"))
                )
        );
    }

    private UpdateEventRequest uRequest() {
        return new UpdateEventRequest(
                "Live sur les KEYCLOACK et KUBERNATES",
                """
            Dans ce live, je montre comment concevoir de A à Z une architecture distribuée multiservice :
            - rendre les services idempotents ;
            - implémenter une saga orchestrée ;
            - mettre en place un cache distribué avec Redis ;
            - choisir entre communication synchrone et asynchrone entre les services ;
            - protéger l'appelant avec un circuit breaker, et l'appelé avec du rate limiting ;
            - implémenter un serveur MCP ;
            - et enfin, déployer le tout sur Kubernetes avec kind.
            """,
                EventCategory.OTHER,
                "Camp Nou",
                "Madrid",
                Instant.now().plus(30, ChronoUnit.DAYS),
                200
        );
    }

    private Event anEvent() {
        Event event = new Event();
        event.setReference("EV-2027-000042");
        event.setTitle("Live sur les microservices");
        event.setDescription("Un événement de démonstration");
        event.setCategory(EventCategory.OTHER);
        event.setVenueName("Accor Arena");
        event.setCity("Paris");
        event.setStartAt(Instant.parse("2027-06-15T18:00:00Z"));
        event.setEndAt(Instant.parse("2027-06-15T22:00:00Z"));
        event.setDurationMinutes(240);
        event.setStatus(EventStatus.ON_SALE);
        event.setCreatedAt(Instant.parse("2027-01-01T10:00:00Z"));
        return event;
    }

    private Event anUEvent() {
        Event event = new Event();
        event.setReference("EV-2027-000003");
        event.setTitle("Live sur les microservices");
        event.setDescription("Un événement de démonstration");
        event.setCategory(EventCategory.OTHER);
        event.setVenueName("Camp Nou");
        event.setCity("Madrid");
        event.setStartAt(Instant.parse("2027-06-15T18:00:00Z"));
        event.setEndAt(Instant.parse("2027-06-15T22:00:00Z"));
        event.setDurationMinutes(200);
        event.setStatus(EventStatus.DRAFT);
        event.setCreatedAt(Instant.parse("2027-01-01T10:00:00Z"));
        return event;
    }

    @Test
    void shouldCreateEvent() {
        // GIVEN
        EventRequest request = aRequest();
        when(eventRepository.nextReferenceNumber()).thenReturn(42L);
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        EventResponse created = eventService.createEvent(request);

        // THEN
        assertThat(created.status()).isEqualTo(EventStatus.DRAFT);
        assertThat(created.reference()).matches("^EV-\\d{4}-\\d{6}$").endsWith("-000042");
        assertThat(created.endAt()).isEqualTo(request.startAt().plus(240, ChronoUnit.MINUTES));
        assertThat(created.seats()).hasSize(275);

        SeatResponse first = created.seats().get(0);
        assertThat(first.section()).isEqualTo("Fosse");
        assertThat(first.row()).isEqualTo("A");
        assertThat(first.number()).isEqualTo(1);
        assertThat(first.price()).isEqualByComparingTo(new BigDecimal("49.99"));
    }

    @Test
    void shouldRejectEventWhenVenueIsAlreadyBooked() {
        // GIVEN : la salle est déjà prise sur ce créneau
        when(eventRepository.existsByVenueNameAndCityAndStatusNotAndStartAtBeforeAndEndAtAfter(
                any(), any(), any(), any(), any())).thenReturn(true);

        // WHEN + THEN
        assertThrows(VenueAlreadyBookedException.class, () -> eventService.createEvent(aRequest()));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldFindEventByReference() {
        // GIVEN
        Event event = anEvent();
        when(eventRepository.findByReference(event.getReference())).thenReturn(Optional.of(event));

        // WHEN
        EventResponse found = eventService.findByReference(event.getReference());

        // THEN
        assertThat(found.reference()).isEqualTo(event.getReference());
        assertThat(found.title()).isEqualTo(event.getTitle());
        assertThat(found.venueName()).isEqualTo(event.getVenueName());
        assertThat(found.city()).isEqualTo(event.getCity());
        assertThat(found.status()).isEqualTo(event.getStatus());
        assertThat(found.startAt()).isEqualTo(event.getStartAt());
        assertThat(found.endAt()).isEqualTo(event.getEndAt());
        verify(eventRepository).findByReference(event.getReference());
    }

    @Test
    void shouldThrowWhenEventReferenceDoesNotExist() {
        // GIVEN
        String reference = "EV-2027-000042";
        when(eventRepository.findByReference(reference)).thenReturn(Optional.empty());

        // WHEN + THEN
        assertThrows(EventNotFoundException.class, () -> eventService.findByReference(reference));
        verify(eventRepository).findByReference(reference);
    }

    @Test
    public void shouldUpdateEvent(){
        //GIVEN
        UpdateEventRequest request = uRequest();
        String reference = "EV-2027-000003";
        when(eventRepository.findByReference(reference)).thenReturn(Optional.of(anUEvent()));
        //when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN

        EventResponse updated = eventService.updateEvent(reference,request);

        //THEN
        assertThat(updated.reference()).matches("^EV-\\d{4}-\\d{6}$").endsWith("-000003");
        assertThat(updated.city()).isEqualTo("Madrid");
        assertThat(updated.venueName()).isEqualTo("Camp Nou");
        assertThat(updated.status()).isEqualTo(EventStatus.DRAFT);
        assertThat(updated.endAt()).isEqualTo(request.startAt().plus(200, ChronoUnit.MINUTES));

    }



}
