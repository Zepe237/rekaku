package com.feusap.rekaku.event_service.exception;

import java.util.UUID;

public class EventNotFoundException extends RuntimeException{
    public EventNotFoundException(String reference){
        super("event with refence " + reference + " not found");
    }

    public EventNotFoundException(UUID id){
        super("event with refence " + id + " not found");
    }
}
