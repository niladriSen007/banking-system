package com.banking.movieservice.dtos.response;

import jakarta.persistence.Column;

public record MovieResponse(
        String title, String genre, String language, Integer durationInMinutes, Float rating, String description
) {
}
