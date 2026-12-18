package com.store.exception;

public class ResourceInUseException extends RuntimeException {

    public ResourceInUseException(String kind, Long id) {
        super("cannot delete " + kind + " " + id + ": products still refer to it");
    }
}
