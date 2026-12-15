package com.stayora.service;

import com.stayora.dto.BookingRequest;
import com.stayora.dto.AvailabilityReservationRequest;
import com.stayora.dto.PropertyAvailabilityResponse;
import com.stayora.client.PropertyClient;
import com.stayora.entity.Booking;
import com.stayora.repository.BookingRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    private final BookingRepository repository = mock(BookingRepository.class);
    private final PropertyClient propertyClient = mock(PropertyClient.class);
    private final BookingServiceImpl service = new BookingServiceImpl(repository, propertyClient);
    private final LocalDate checkIn = LocalDate.of(2027, 1, 10);
    private final LocalDate checkOut = LocalDate.of(2027, 1, 15);
    private BookingRequest validRequest(LocalDate start, LocalDate end, long propertyId) {
        return new BookingRequest(start, end, propertyId, 12, 2, false);
    }

    private void mockProperty(long availability, int guestCapacity) {
        PropertyAvailabilityResponse property = new PropertyAvailabilityResponse();
        property.setAvailability((int) availability);
        property.setGuestsAllowed(guestCapacity);
        when(propertyClient.getProperty(7)).thenReturn(property);
    }

    @Test
    void availableDatesReserveAndSaveConfirmedBooking() {
        mockProperty(3, 4);
        when(propertyClient.reserveAvailability(eq(7L), any())).thenReturn(42L);

        var response = service.bookProperty(validRequest(checkIn, checkOut, 7));
        var captor = org.mockito.ArgumentCaptor.forClass(Booking.class);
        verify(repository).saveAndFlush(captor.capture());
        assertEquals(0, captor.getValue().getId());
        assertEquals(7, captor.getValue().getPropertyId());
        assertEquals(12, captor.getValue().getUserId());
        assertEquals(2, captor.getValue().getGuestsCount());
        assertEquals(checkIn, captor.getValue().getCheckIn());
        assertEquals(checkOut, captor.getValue().getCheckOut());
        assertTrue(captor.getValue().isBookingStatus());
        var reservationCaptor = org.mockito.ArgumentCaptor.forClass(AvailabilityReservationRequest.class);
        verify(propertyClient).reserveAvailability(eq(7L), reservationCaptor.capture());
        assertEquals(2, reservationCaptor.getValue().getGuestsCount());
        assertEquals(checkIn, reservationCaptor.getValue().getCheckIn());
        assertEquals(checkOut, reservationCaptor.getValue().getCheckOut());
        assertEquals(42L, captor.getValue().getAvailabilityReservationId());
        assertEquals(42L, response.getAvailabilityReservationId());
        assertEquals(7L, response.getPropertyId());
        assertEquals(12L, response.getUserId());
        assertEquals(checkIn, response.getCheckIn());
        assertEquals(checkOut, response.getCheckOut());
    }

    @Test
    void missingDatesOrInvalidFieldsRejectBeforeExternalCalls() {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(validRequest(checkIn, checkIn, 7)));
        assertEquals(400, error.getStatusCode().value());
        assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(validRequest(null, checkOut, 7)));
        assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(validRequest(checkIn, checkOut, 0)));
        verifyNoInteractions(repository, propertyClient);
    }

    @Test
    void guestCountAbovePropertyCapacityRejectsWithoutReservation() {
        mockProperty(2, 1);

        var error = assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(validRequest(checkIn, checkOut, 7)));
        assertEquals(400, error.getStatusCode().value());
        verify(propertyClient, never()).reserveAvailability(anyLong(), any());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void invalidGuestOrUserCountsAreRejectedBeforeDatabaseAccess() {
        assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(new BookingRequest(checkIn, checkOut, 7, 12, 0, false)));
        assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(new BookingRequest(checkIn, checkOut, 7, 0, 2, false)));
        assertThrows(ResponseStatusException.class,
                () -> service.bookProperty(validRequest(checkOut, checkIn, 7)));
        verifyNoInteractions(repository, propertyClient);
    }
}
