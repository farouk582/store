package com.store.exception;

public class PriceChangeTooLargeException extends RuntimeException {

    public PriceChangeTooLargeException(int oldPrice, int newPrice) {
        super("the price can change by at most half of the current price at once (current: "
                + oldPrice + ", requested: " + newPrice + ")");
    }
}
