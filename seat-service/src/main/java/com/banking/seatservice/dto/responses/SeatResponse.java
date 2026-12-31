package com.banking.seatservice.dto.responses;

import com.banking.seatservice.entity.SeatStatus;

public record SeatResponse(
        String seatNumber,
        SeatStatus status
) {
}
