package com.feusap.rekaku.event_service.dto;

import java.math.BigDecimal;

public record SeatResponse(String section, String row, int number, BigDecimal price) {}