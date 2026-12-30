package com.banking.movieservice.dtos.requests;

import java.time.Instant;

public record MovieCursor(
        Instant createdAt,
        Long id
) {
}
