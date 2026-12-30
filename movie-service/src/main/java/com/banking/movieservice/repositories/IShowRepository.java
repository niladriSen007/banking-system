package com.banking.movieservice.repositories;


import com.banking.movieservice.entity.Shows;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IShowRepository extends JpaRepository<Shows, Long> {

    List<Shows> findByMovieIdOrderByShowTime(Long id);

    @Query("""
                SELECT s FROM shows s 
                JOIN FETCH s.movie m 
                JOIN FETCH s.theatre t 
                WHERE (:city IS NULL OR LOWER(t.city) = LOWER(:city)) 
                AND (:genre IS NULL OR LOWER(m.genre) = LOWER(:genre))
                ORDER BY s.showTime
            """)
    List<Shows> searchShows(@Param("city") String city, @Param("genre") String genre);
}
