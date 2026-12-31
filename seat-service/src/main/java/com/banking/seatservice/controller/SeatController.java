package com.banking.seatservice.controller;

import com.banking.seatservice.dto.common.ApiResponse;
import com.banking.seatservice.dto.requests.SeatRequest;
import com.banking.seatservice.dto.responses.SeatResponse;
import com.banking.seatservice.service.ISeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seats")
public class SeatController {
    private final ISeatService seatService;

    @GetMapping("/show/{showId}")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> getShowsSeats(@PathVariable String showId) {
        return ResponseEntity.ok(ApiResponse.success(seatService.getShowSeats(showId)));
    }

    @PostMapping("/internal/hold")
    public ResponseEntity<ApiResponse<Void>> holdSeats(@Valid @RequestBody SeatRequest seatRequest) {
        return ResponseEntity.ok(ApiResponse.success(seatService.holdSeats(seatRequest)));
    }

    @PostMapping("/internal/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmSeats(@Valid @RequestBody SeatRequest seatRequest) {
        return ResponseEntity.ok(ApiResponse.success(seatService.confirmSeats(seatRequest)));
    }

    @PostMapping("/internal/release")
    public ResponseEntity<ApiResponse<Void>> releaseSeats(@Valid @RequestBody SeatRequest seatRequest) {
        return ResponseEntity.ok(ApiResponse.success(seatService.releaseSeats(seatRequest)));
    }
}
