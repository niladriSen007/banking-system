package com.banking.seatservice.mapper;

import com.banking.seatservice.dto.responses.SeatResponse;
import com.banking.seatservice.entity.Seats;

public class Mapper {
    public static SeatResponse ToSeatResponse(Seats seats) {
        return new SeatResponse(seats.getSeatNumber(), seats.getStatus());
    }
}
