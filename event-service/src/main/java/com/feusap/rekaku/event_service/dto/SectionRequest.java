package com.feusap.rekaku.event_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record SectionRequest(
        @NotBlank String name,
        @NotNull @Min(1) @Max(26) Integer rows,          // rangées A à Z
        @NotNull @Min(1) @Max(100) Integer seatsPerRow,
        @NotNull @DecimalMin("0.00") BigDecimal price
) {}

