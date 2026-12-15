package com.stayora.dto;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Complete booking record and stay duration")
public record UserBookingDetailsResponse(
        @Schema(description = "Unique booking database ID", example = "104") long bookingId,
        @Schema(description = "User who made the booking", example = "42") long userId,
        @Schema(description = "Booked property ID", example = "18") long propertyId,
        @Schema(description = "Arrival date", example = "2026-12-20") LocalDate checkIn,
        @Schema(description = "Departure date (exclusive)", example = "2026-12-24") LocalDate checkOut,
        @Schema(description = "Number of guests", example = "2") int guestsCount,
        @Schema(description = "Whether the booking is confirmed", example = "true") boolean bookingStatus,
        @Schema(description = "Linked property availability reservation ID", example = "301") Long availabilityReservationId,
        @Schema(description = "Number of nights between check-in and check-out", example = "4") long nights) {
}
