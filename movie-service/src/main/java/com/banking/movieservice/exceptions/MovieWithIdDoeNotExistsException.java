package com.banking.movieservice.exceptions;

public class MovieWithIdDoeNotExistsException extends RuntimeException {
    public MovieWithIdDoeNotExistsException(String message) {
        super(message);
    }
}
