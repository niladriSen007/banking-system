package com.banking.movieservice.services;

import com.banking.movieservice.dtos.response.ShowResponse;
import com.banking.movieservice.dtos.shared.ApiResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface IShowService {
    List<ShowResponse> getShowsForMovie(String id);

    ShowResponse getShowDetails(String showId);

    List<ShowResponse> searchShows(String city, String genre);
}
