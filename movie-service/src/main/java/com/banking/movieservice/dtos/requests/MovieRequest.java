package com.banking.movieservice.dtos.requests;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MovieRequest {
    @NotBlank(message = "Movie title must be available")
    private String title;

    @NotBlank(message = "Movie genre must be available")
    private String genre;

    @NotBlank(message = "Movie language must be available")
    private String language;

    @NotBlank(message = "Movie duration must be available")
    private Integer durationInMinutes;

    @NotBlank(message = "Movie description must be available")
    private String description;
}
