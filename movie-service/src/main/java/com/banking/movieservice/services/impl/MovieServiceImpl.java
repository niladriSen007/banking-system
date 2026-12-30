package com.banking.movieservice.services.impl;

import com.banking.commonlogging.annotation.LogExecution;
import com.banking.movieservice.dtos.requests.MovieCursor;
import com.banking.movieservice.dtos.requests.MovieRequest;
import com.banking.movieservice.dtos.response.CursorPageResponse;
import com.banking.movieservice.dtos.response.MovieResponse;
import com.banking.movieservice.entity.Movie;
import com.banking.movieservice.exceptions.MovieTitleAlreadyExistsException;
import com.banking.movieservice.exceptions.MovieWithIdDoeNotExistsException;
import com.banking.movieservice.mapper.Mapper;
import com.banking.movieservice.repositories.IMovieRepository;
import com.banking.movieservice.services.IMovieService;
import com.banking.movieservice.utils.CursorCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.print.Pageable;
import java.util.ArrayList;
import java.util.List;

// TODO: REDIS IMPLEMENTATION

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements IMovieService {

    private final IMovieRepository movieRepository;
    private final CursorCodec cursorCodec;

    @Override
    @Transactional
    @LogExecution("CREATE_MOVIE")
    public MovieResponse createMovie(MovieRequest movieRequest) {
        String movieTitle = movieRequest.getTitle();
        boolean existsByTitle = movieRepository.existsByTitle(movieTitle);
        if (existsByTitle) {
            throw new MovieTitleAlreadyExistsException("Movie title " + movieTitle + " already exists");
        }
        Movie movie = Movie.builder()
                .title(movieTitle)
                .description(movieRequest.getDescription())
                .genre(movieRequest.getGenre())
                .rating(0.0f)
                .language(movieRequest.getLanguage())
                .durationInMinutes(movieRequest.getDurationInMinutes())
                .build();
        Movie savedMovie = movieRepository.save(movie);
        return Mapper.ToMovieResponse(savedMovie);
    }

    @Override
    public CursorPageResponse<MovieResponse> getMovies(String cursor, int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100"
            );
        }

        Pageable pageable = (Pageable) PageRequest.of(0, limit + 1);

        List<Movie> movies;

        //First page
        if (cursor == null || cursor.isBlank()) {
            movies = movieRepository.findFirstPage(pageable);
        } else {
            MovieCursor decodedCursor = cursorCodec.decode(cursor);
            // Fetching Next page
            movies = movieRepository.findNextPage(decodedCursor.createdAt(), decodedCursor.id(), pageable);
        }

        // Checking that wheather the next page exists or not
        boolean hasNextPage = movies.size() > limit;

        // Remove Extra Movie Records
        if (hasNextPage) {
            movies = new ArrayList<>(movies.subList(0, limit));
        }

        // Generate Next Cursor
        String nextCursor = null;

        if (hasNextPage && !movies.isEmpty()) {
            Movie lastMovie = movies.get(movies.size() - 1);
            nextCursor = cursorCodec.encode(new MovieCursor(lastMovie.getCreatedAt(), lastMovie.getId()));
        }

        List<MovieResponse> movieResponseList = movies.stream().map(Mapper::ToMovieResponse).toList();

        return new CursorPageResponse<MovieResponse>(
                movieResponseList,
                nextCursor,
                hasNextPage,
                limit
        );

    }

    @Override
    public MovieResponse getMovieDetails(String id) {
        Movie movieById = movieRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new MovieWithIdDoeNotExistsException("Invalid movie id. Movie with id " + id + " does not exists"));
        return Mapper.ToMovieResponse(movieById);
    }
}