package com.banking.movieservice.controllers;

import com.banking.movieservice.dtos.requests.MovieRequest;
import com.banking.movieservice.dtos.response.CursorPageResponse;
import com.banking.movieservice.dtos.response.MovieResponse;
import com.banking.movieservice.dtos.response.ShowResponse;
import com.banking.movieservice.dtos.shared.ApiResponse;
import com.banking.movieservice.services.IMovieService;
import com.banking.movieservice.services.IShowService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestControllerAdvice
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieController {
    private final IMovieService movieService;
    private final IShowService showService;

    @PostMapping
    public ResponseEntity<ApiResponse<MovieResponse>> createMovie(@RequestBody MovieRequest movieRequest) {
        return ResponseEntity.ok(ApiResponse.success(movieService.createMovie(movieRequest)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CursorPageResponse<MovieResponse>>> getMovies(
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(movieService.getMovies(cursor, limit)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovie(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(movieService.getMovieDetails(id)));
    }

    @GetMapping("/{id}/shows")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShowsForMovie(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(showService.getShowsForMovie(id)));
    }

}