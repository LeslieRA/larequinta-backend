package com.larequinta.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String recurso, Object id) {
        super(recurso + " con ID " + id + " no encontrado");
    }
}