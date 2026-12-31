package com.banking.seatservice.dto.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatRequest {

    @NotNull(message = "Show id is required")
    private Long showId;

    @NotEmpty(message = "At least 1 seat must be selected")
    @Size(max = 10, message = "At most 10 seats can be booked")
    private List<String> seatNumbers;

    @NotNull(message = "User is cannot be empty")
    private Long userId;
}
