package com.banking.movieservice.dtos.requests;

public record CursorPageRequest(
        String cursor,
        int limit
) {
    public CursorPageRequest {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100"
            );
        }
    }
}
