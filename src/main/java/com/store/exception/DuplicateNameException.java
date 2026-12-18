package com.store.exception;

public class DuplicateNameException extends RuntimeException {

    public DuplicateNameException(String kind, String name) {
        super("a " + kind + " with the name '" + name + "' already exists");
    }
}
