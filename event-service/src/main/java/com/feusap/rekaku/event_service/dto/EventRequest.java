package com.feusap.rekaku.event_service.dto;

import com.feusap.rekaku.event_service.domain.EventCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public record EventRequest(
        @NotBlank
        String title,
        @NotBlank
        String description,
        @NotNull
        EventCategory category,
        @NotBlank
        String venueName,
        @NotBlank
        String city,
        @NotNull @Future
        Instant startAt,
        @NotNull @Min(1) @Max(600)
        Integer durationMinutes,
        @NotEmpty @Valid List<SectionRequest> sections

) {
}
