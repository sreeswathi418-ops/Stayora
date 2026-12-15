package com.stayora.dto;

import java.time.LocalDate;

public class BookingResponse {
    private long id;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private long propertyId;
    private long userId;
    private int guestsCount;
    private boolean bookingStatus;
    private Long availabilityReservationId;

    public BookingResponse() {
    }

    public BookingResponse(long id, LocalDate checkIn, LocalDate checkOut, long propertyId, long userId,
            int guestsCount, boolean bookingStatus, Long availabilityReservationId) {
        this.id = id;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.propertyId = propertyId;
        this.userId = userId;
        this.guestsCount = guestsCount;
        this.bookingStatus = bookingStatus;
        this.availabilityReservationId = availabilityReservationId;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public long getPropertyId() { return propertyId; }
    public void setPropertyId(long propertyId) { this.propertyId = propertyId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public int getGuestsCount() { return guestsCount; }
    public void setGuestsCount(int guestsCount) { this.guestsCount = guestsCount; }
    public boolean isBookingStatus() { return bookingStatus; }
    public void setBookingStatus(boolean bookingStatus) { this.bookingStatus = bookingStatus; }
    public Long getAvailabilityReservationId() { return availabilityReservationId; }
    public void setAvailabilityReservationId(Long availabilityReservationId) {
        this.availabilityReservationId = availabilityReservationId;
    }
}
