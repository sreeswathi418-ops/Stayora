package com.stayora.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "bookings", indexes = @Index(name = "idx_booking_property_dates", columnList = "property_id,check_in,check_out"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long id;

    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @Column(name = "property_id", nullable = false)
    private long propertyId;

    @Column(name = "user_id", nullable = false)
    private long userId;

    @Column(name = "guests_count", nullable = false)
    private int guestsCount;

    @Column(name = "booking_status", nullable = false)
    private boolean bookingStatus;

    @Column(name = "availability_reservation_id", nullable = false, unique = true)
    private Long availabilityReservationId;
}
