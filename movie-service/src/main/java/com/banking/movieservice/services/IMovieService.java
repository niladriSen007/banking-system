package com.banking.movieservice.services;

import com.banking.movieservice.dtos.requests.MovieRequest;
import com.banking.movieservice.dtos.response.CursorPageResponse;
import com.banking.movieservice.dtos.response.MovieResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public interface IMovieService{

    MovieResponse createMovie(MovieRequest movieRequest);

    CursorPageResponse<MovieResponse> getMovies(String cursor, @Min(1) @Max(100) int limit);

    MovieResponse getMovieDetails(String id);
}