package com.banking.seatservice.repository;

import com.banking.seatservice.dto.responses.SeatResponse;
import com.banking.seatservice.entity.Seats;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ISeatRepository extends JpaRepository<Seats, Long> {
    List<Seats> findByShowIdOrderByIdAsc(String showId);

    @Query("""
                SELECT s FROM seats s WHERE s.showId = :showId AND s.seatNumber IN(:seatNumbers) ORDER BY s.id ASC
            """)
    List<Seats> findByShowIdAndSeatNumbers(@Param("showId") Long showId, @Param("seatNumbers") List<String> seatNumbers);
}
