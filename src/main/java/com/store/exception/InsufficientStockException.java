package com.store.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String productName, int stock, int quantity) {
        super("cannot sell " + quantity + " of '" + productName + "': only " + stock + " in stock");
    }
}
