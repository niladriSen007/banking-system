package com.banking.movieservice.services.impl;

import com.banking.movieservice.dtos.response.ShowResponse;
import com.banking.movieservice.entity.Shows;
import com.banking.movieservice.exceptions.ShowNotFoundException;
import com.banking.movieservice.mapper.Mapper;
import com.banking.movieservice.repositories.IShowRepository;
import com.banking.movieservice.services.IShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowServiceImpl implements IShowService {

    private final IShowRepository showRepository;

    @Override
    public List<ShowResponse> getShowsForMovie(String id) {
        List<Shows> showsForMovie = showRepository.findByMovieIdOrderByShowTime(Long.valueOf(id));
        return showsForMovie.stream().map(Mapper::ToShowResponse).toList();
    }

    @Override
    public ShowResponse getShowDetails(String showId) {
        Shows showDetails = showRepository.findById(Long.valueOf(showId)).orElseThrow(() -> new ShowNotFoundException("Show with id " + showId + " does not exist"));
        return Mapper.ToShowResponse(showDetails);
    }

    @Override
    public List<ShowResponse> searchShows(String city, String genre) {
        return List.of();
    }
}
