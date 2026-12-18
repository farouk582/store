package com.store.exception;

public class SupplierNotFoundException extends RuntimeException {

    public SupplierNotFoundException(Long id) {
        super("no supplier with id " + id);
    }
}
