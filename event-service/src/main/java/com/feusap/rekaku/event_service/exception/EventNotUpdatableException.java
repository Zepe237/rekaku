package com.feusap.rekaku.event_service.exception;

import com.feusap.rekaku.event_service.domain.EventStatus;

public class EventNotUpdatableException extends RuntimeException {
    public EventNotUpdatableException(String reference, EventStatus status) {
        super("Event " + reference + " cannot be updated: its status is " + status);
    }
}
