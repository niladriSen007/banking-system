package com.banking.movieservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.banking.movieservice.entity.Theatre;

@Repository
public interface ITheatreRepository extends JpaRepository<Theatre, Long> {

}
