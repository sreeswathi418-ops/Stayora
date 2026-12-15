package com.stayora.service;

import com.stayora.dto.BookingRequest;
import com.stayora.dto.BookingResponse;
import java.time.LocalDate;
import com.stayora.entity.Booking;
import java.util.List;

public interface BookingService {
    BookingResponse bookProperty(BookingRequest request);

    String deleteBooking(long userId, long propertyId, LocalDate checkIn, LocalDate checkOut);

    List<Booking> displayBookingsByUserId(long userId);
}
