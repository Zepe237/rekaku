package com.feusap.rekaku.event_service.controller;

import com.feusap.rekaku.event_service.dto.EventRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/event")
public class EventController {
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
    private String createEvent(@Valid @RequestBody EventRequest eventRequest){
        return "new Eventresponse()";
    }
}
