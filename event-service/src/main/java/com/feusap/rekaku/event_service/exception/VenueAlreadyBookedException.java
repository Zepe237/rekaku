package com.feusap.rekaku.event_service.exception;

import java.time.Instant;

public class VenueAlreadyBookedException extends RuntimeException {
    public VenueAlreadyBookedException(String venueName, String city, Instant startAt, Instant endAt) {
        super("Venue " + venueName + " (" + city + ") is already booked between "
                + startAt + " and " + endAt);
    }
}
