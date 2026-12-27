package com.feusap.rekaku.event_service.exception;

public class MethodArgumentNotValidException extends RuntimeException{
    public MethodArgumentNotValidException(String description){
        super("The event  is"+ description + "not accepted because of empty title" );
    }
}
