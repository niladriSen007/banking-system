package com.banking.seatservice.exceptions;

public class SeatAlreadyLockedBySomeOtherUserException extends RuntimeException {
    public SeatAlreadyLockedBySomeOtherUserException(String message) {
        super(message);
    }
}
