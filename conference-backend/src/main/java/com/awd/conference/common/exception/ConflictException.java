package com.awd.conference.common.exception;

/** Règle métier violée (email déjà utilisé, conférence complète, ...) → 409 Conflict. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
