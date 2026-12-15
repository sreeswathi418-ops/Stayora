package com.stayora.dto;

import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
    private LocalDate checkIn;
    private LocalDate checkOut;
    private long propertyId;
    private long userId;
    private int guestsCount;
    private boolean bookingStatus;
}
