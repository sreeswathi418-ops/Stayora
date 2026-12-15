package com.stayora.dto;

import java.time.LocalDate;

public class AvailabilityReservationRequest {
    private int guestsCount;
    private LocalDate checkIn;
    private LocalDate checkOut;

    public AvailabilityReservationRequest() {
    }

    public AvailabilityReservationRequest(int guestsCount, LocalDate checkIn, LocalDate checkOut) {
        this.guestsCount = guestsCount;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public int getGuestsCount() { return guestsCount; }
    public void setGuestsCount(int guestsCount) { this.guestsCount = guestsCount; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
}
