package com.feusap.rekaku.event_service.dto;

import com.feusap.rekaku.event_service.domain.EventCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public record UpdateEventRequest(
        @NotBlank @Size(max = 150) String title,
        String description,
        @NotNull EventCategory category,
        @NotBlank String venueName,
        @NotBlank String city,
        @NotNull @Future Instant startAt,
        @NotNull @Min(1) @Max(600) Integer durationMinutes
) {}