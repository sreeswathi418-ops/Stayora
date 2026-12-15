package com.stayora.repository;

import com.stayora.entity.AvailabilityReservation;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AvailabilityReservationRepository extends JpaRepository<AvailabilityReservation, Long> {
    @Query("select count(r) from AvailabilityReservation r where r.propertyId = :propertyId "
            + "and r.checkIn < :checkOut and r.checkOut > :checkIn")
    long countOverlappingReservations(@Param("propertyId") long propertyId,
            @Param("checkIn") LocalDate checkIn, @Param("checkOut") LocalDate checkOut);
}
