package com.stayora.repository;

import com.stayora.entity.Property;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByCountryIgnoreCaseOrderByPropertyIdAsc(String country);

    @Query("select p from Property p where "
            + "lower(p.country) like lower(concat('%', :query, '%')) or "
            + "lower(p.city) like lower(concat('%', :query, '%')) or "
            + "lower(p.address) like lower(concat('%', :query, '%')) or "
            + "lower(p.propertyName) like lower(concat('%', :query, '%')) "
            + "order by p.propertyId asc")
    List<Property> searchByLocationOrName(@Param("query") String query);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Property p where p.propertyId = :propertyId")
    Optional<Property> findByIdForUpdate(@Param("propertyId") long propertyId);
}
