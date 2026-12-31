package com.banking.seatservice.service;

import com.banking.seatservice.dto.common.ApiResponse;
import com.banking.seatservice.dto.requests.SeatRequest;
import com.banking.seatservice.dto.responses.SeatResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ISeatService {
    List<SeatResponse> getShowSeats(String showId);

    Void holdSeats(@Valid SeatRequest seatRequest);

    Void confirmSeats(@Valid SeatRequest seatRequest);
    Void releaseSeats(@Valid SeatRequest seatRequest);
}
