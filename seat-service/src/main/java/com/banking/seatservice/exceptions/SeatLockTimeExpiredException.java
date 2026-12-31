package com.banking.seatservice.exceptions;

public class SeatLockTimeExpiredException extends RuntimeException {
    public SeatLockTimeExpiredException(String message) {
        super(message);
    }
}
