package com.banking.movieservice.exceptions;

public class MovieTitleAlreadyExistsException extends RuntimeException {
    public MovieTitleAlreadyExistsException(String message) {
        super(message);
    }
}
