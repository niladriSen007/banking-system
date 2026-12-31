package com.banking.seatservice.exceptions;

public class NoSeatsAvailableForThisShowException extends RuntimeException {
    public NoSeatsAvailableForThisShowException(String message) {
        super(message);
    }
}
