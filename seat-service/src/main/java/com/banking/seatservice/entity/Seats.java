package com.banking.seatservice.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seats", schema = "banking", uniqueConstraints = @UniqueConstraint(
        columnNames = {
                "show_id", "seat_number"
        }
))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long showId;

    private String seatNumber;

    @Enumerated(EnumType.STRING)
    private SeatStatus status;

    private Long bookedBy;

    @Version
    private Integer version;
}
