package com.feusap.rekaku.event_service.dto;

import com.feusap.rekaku.event_service.domain.EventCategory;
import com.feusap.rekaku.event_service.domain.EventStatus;
import com.feusap.rekaku.event_service.domain.Seat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public record EventResponse(
        @NotBlank
        String reference,
        @NotBlank
        String title,
        String description,
        @NotNull
        EventCategory category,
        @NotBlank
        String venueName,
        @NotBlank
        String city,
        @NotNull
        Instant startAt,
        @NotNull
        Instant endAt,
        @NotNull @Min(1) @Max(600)
        Integer durationMinutes,
        @NotNull
        EventStatus status,
        @NotNull
        Instant createdAt,
        List<SeatResponse> seats
) {
}
