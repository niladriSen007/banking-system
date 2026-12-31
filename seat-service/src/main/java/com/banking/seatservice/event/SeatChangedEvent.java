package com.banking.seatservice.event;

import com.banking.seatservice.entity.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatChangedEvent {
    private String showId;
    private String seatNumber;
    private SeatStatus status;
}
