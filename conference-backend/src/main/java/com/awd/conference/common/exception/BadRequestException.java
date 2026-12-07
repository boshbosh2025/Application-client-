package com.awd.conference.common.exception;

/** Données incohérentes envoyées par le client → 400 Bad Request. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
