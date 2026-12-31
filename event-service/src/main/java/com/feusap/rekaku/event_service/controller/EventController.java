package com.feusap.rekaku.event_service.controller;

import com.feusap.rekaku.event_service.dto.EventRequest;
import com.feusap.rekaku.event_service.dto.EventResponse;
import com.feusap.rekaku.event_service.dto.UpdateEventRequest;
import com.feusap.rekaku.event_service.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/event")
@AllArgsConstructor
public class EventController {
    private final EventService eventService;
    @Operation(summary = "create event", description = "Create Event with places")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Request created"
                    )
            }
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public EventResponse createEvent(@Valid @RequestBody EventRequest eventRequest){
        return eventService.createEvent(eventRequest);
    }

    @Operation(summary = "Get event by reference", description = "get events by reference")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Event found"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Event not found"
                    )
            }
    )
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{reference}")
    public EventResponse findByReference(@PathVariable String reference){
        return eventService.findByReference(reference);
    }

    @Operation(summary = "Update event", description = "Update the details of an event (seats are not changed)")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Event updated"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid fields"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Event not found"
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Venue already booked, or event cancelled or completed"
                    )
            }
    )
    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/{reference}")
    public EventResponse updateEvent(@PathVariable String reference,
                                     @Valid @RequestBody UpdateEventRequest request) {
        return eventService.updateEvent(reference, request);
    }

    @Operation(summary = "Delete event", description = "Delete existiong event")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Event has been deleted"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @DeleteMapping("/{reference}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public EventResponse deleteEvent(@PathVariable String reference){
        return eventService.deleteEvent(reference);
    }
}
