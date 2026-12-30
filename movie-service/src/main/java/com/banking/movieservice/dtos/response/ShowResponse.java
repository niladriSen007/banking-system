package com.banking.movieservice.dtos.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ShowResponse(
        Long showId,
        Long movieId,
        String movieTitle,
        String genre,
        String theatreName,
        String city,
        String locality,
        String address,
        Instant showTime,
        BigDecimal ticketPrice
) {
}
