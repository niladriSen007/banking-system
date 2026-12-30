package com.banking.movieservice.repositories;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.banking.movieservice.entity.Movie;

import java.awt.print.Pageable;
import java.time.Instant;
import java.util.List;

@Repository
public interface IMovieRepository extends JpaRepository<Movie, Long> {

    boolean existsByTitle(String movieTitle);

    // To get the first page
    @Query("""
        SELECT m
        FROM Movie m
        ORDER BY m.createdAt DESC, m.id DESC
    """)
    List<Movie> findFirstPage(Pageable pageable);


    // Next Pages
    @Query("""
                SELECT m
                FROM Movie m
                where m.createdAt < :createdAt
                OR (m.createdAt = :createdAt AND m.id < :id)
                ORDER BY m.createdAt DESC,m.id DESC
            """)
    List<Movie> findNextPage(@Param("createdAt")Instant createdAt,@Param("id")Long id, Pageable pageable);

    boolean existsById(String id);
}
