package com.stayora.service;

import com.stayora.dto.BookingRequest;
import com.stayora.dto.BookingResponse;
import com.stayora.dto.AvailabilityReservationRequest;
import com.stayora.client.PropertyClient;
import com.stayora.dto.PropertyAvailabilityResponse;
import com.stayora.entity.Booking;
import com.stayora.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import feign.FeignException;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final PropertyClient propertyClient;

    @Override
    @Transactional(readOnly = true)
    public List<Booking> displayBookingsByUserId(long userId) {
        if (userId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID must be positive");
        }
        return bookingRepository.findByUserIdOrderByCheckInDesc(userId);
    }

    // Serializable isolation prevents concurrent overlapping bookings from both committing.
    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public BookingResponse bookProperty(BookingRequest request) {
        if (request.getPropertyId() <= 0 || request.getUserId() <= 0 || request.getGuestsCount() <= 0
                || request.getCheckIn() == null || request.getCheckOut() == null
                || !request.getCheckOut().isAfter(request.getCheckIn())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Positive property, user, and guest counts and check-out after check-in are required");
        }

        PropertyAvailabilityResponse property;
        try {
            property = propertyClient.getProperty(request.getPropertyId());
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found", exception);
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Property service is unavailable", exception);
        }
        if (property == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found");
        }
        if (request.getGuestsCount() > property.getGuestsAllowed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Guest count exceeds property capacity");
        }
        Long reservationId;
        // PropertyService atomically reserves this date range against the property's unit count.
        try {
            reservationId = propertyClient.reserveAvailability(request.getPropertyId(), new AvailabilityReservationRequest(
                    request.getGuestsCount(), request.getCheckIn(), request.getCheckOut()));
            if (reservationId == null || reservationId <= 0) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Property service did not return a valid reservation ID");
            }
        } catch (FeignException.Conflict exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not available");
        } catch (FeignException.BadRequest exception) {
            String propertyServiceError = exception.contentUTF8();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    propertyServiceError.isBlank() ? "Property rejected the availability request"
                            : propertyServiceError,
                    exception);
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found");
        } catch (FeignException.Unauthorized exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Property service rejected the authorization token", exception);
        } catch (FeignException.Forbidden exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to reserve this property", exception);
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not reserve property availability", exception);
        }

        Booking booking = new Booking();
        booking.setPropertyId(request.getPropertyId());
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());
        booking.setUserId(request.getUserId());
        booking.setGuestsCount(request.getGuestsCount());
        // A booking is confirmed only after this method has passed availability validation.
        booking.setBookingStatus(true);
        booking.setAvailabilityReservationId(reservationId);
        try {
            bookingRepository.saveAndFlush(booking);
        } catch (RuntimeException bookingFailure) {
            try {
                propertyClient.releaseAvailability(request.getPropertyId(), reservationId);
            } catch (FeignException compensationFailure) {
                bookingFailure.addSuppressed(compensationFailure);
            }
            throw bookingFailure;
        }
        return new BookingResponse(booking.getId(), booking.getCheckIn(), booking.getCheckOut(),
                booking.getPropertyId(), booking.getUserId(), booking.getGuestsCount(),
                booking.isBookingStatus(), booking.getAvailabilityReservationId());
    }

    @Override
    public String deleteBooking(long userId, long propertyId, LocalDate checkIn, LocalDate checkOut) {
        if (userId <= 0 || propertyId <= 0 || checkIn == null || checkOut == null
                || !checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Positive user and property IDs and check-out after check-in are required");
        }

        List<Booking> matches = bookingRepository.findMatchingBookings(
                userId, propertyId, checkIn, checkOut);
        if (matches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        if (matches.size() > 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "More than one booking matches; use a booking ID to identify it uniquely");
        }

        Booking booking = matches.getFirst();
        try {
            propertyClient.releaseAvailability(propertyId, booking.getAvailabilityReservationId());
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not release the property availability", exception);
        }

        try {
            bookingRepository.delete(booking);
            bookingRepository.flush();
        } catch (RuntimeException deletionFailure) {
            try {
                Long restoredReservationId = propertyClient.reserveAvailability(propertyId,
                        new AvailabilityReservationRequest(booking.getGuestsCount(), booking.getCheckIn(),
                                booking.getCheckOut()));
                booking.setAvailabilityReservationId(restoredReservationId);
            } catch (RuntimeException compensationFailure) {
                deletionFailure.addSuppressed(compensationFailure);
            }
            throw deletionFailure;
        }

        return "Booking deleted successfully";
    }
}
