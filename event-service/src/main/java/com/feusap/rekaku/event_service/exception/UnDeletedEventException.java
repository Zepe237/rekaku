package com.feusap.rekaku.event_service.exception;

import com.feusap.rekaku.event_service.domain.EventStatus;

public class UnDeletedEventException extends RuntimeException{
    public UnDeletedEventException(String reference, EventStatus status){
        super("event with reference: "+ reference + " cannot be delete due to status "+ status);
    }
}
