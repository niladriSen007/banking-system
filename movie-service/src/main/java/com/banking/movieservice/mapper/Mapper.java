package com.banking.movieservice.mapper;

import com.banking.movieservice.dtos.response.MovieResponse;
import com.banking.movieservice.dtos.response.ShowResponse;
import com.banking.movieservice.entity.Movie;
import com.banking.movieservice.entity.Shows;

public class Mapper {
    public static MovieResponse ToMovieResponse(Movie movie) {
        return new MovieResponse(movie.getTitle(), movie.getGenre(), movie.getLanguage(), movie.getDurationInMinutes(), movie.getRating(), movie.getDescription());
    }

    public static ShowResponse ToShowResponse(Shows show) {
        return new ShowResponse(show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getGenre(),
                show.getTheatre().getName(),
                show.getTheatre().getCity(),
                show.getTheatre().getLocality(),
                show.getTheatre().getAddress(),
                show.getShowTime(),
                show.getPrice());
    }
}
