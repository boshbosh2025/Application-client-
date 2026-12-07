package com.awd.conference.common.exception;

/** Ressource introuvable → 404 Not Found. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " introuvable avec l'id " + id);
    }
}
