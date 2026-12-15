package com.stayora.repository;

import com.stayora.entity.Booking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCheckInDesc(long userId);

    @Query("select b from Booking b where b.userId = :userId and b.propertyId = :propertyId "
            + "and b.checkIn = :checkIn and b.checkOut = :checkOut")
    List<Booking> findMatchingBookings(@Param("userId") long userId,
            @Param("propertyId") long propertyId, @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut);

    @Query("select count(b) from Booking b where b.propertyId = :propertyId "
            + "and b.bookingStatus = true and b.checkIn < :checkOut and b.checkOut > :checkIn")
    long countConfirmedOverlappingBookings(@Param("propertyId") long propertyId,
            @Param("checkIn") LocalDate checkIn, @Param("checkOut") LocalDate checkOut);
}
