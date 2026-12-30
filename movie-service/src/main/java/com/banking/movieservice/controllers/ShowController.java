package com.banking.movieservice.controllers;

import com.banking.movieservice.dtos.response.ShowResponse;
import com.banking.movieservice.dtos.shared.ApiResponse;
import com.banking.movieservice.services.IShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestControllerAdvice
@RequestMapping("/api/v1/shows")
@RequiredArgsConstructor
public class ShowController {

    private final IShowService showService;

    @GetMapping("/shows/{showId}")
    public ResponseEntity<ApiResponse<ShowResponse>> getShowDetails(@PathVariable String showId) {
        return ResponseEntity.ok(ApiResponse.success(showService.getShowDetails(showId)));
    }

    @GetMapping("/shows/search")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> searchShows(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String genre
    ) {
        return ResponseEntity.ok(ApiResponse.success(showService.searchShows(city, genre)));
    }
}
