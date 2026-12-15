package com.stayora.repository;

import com.stayora.entity.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    long countByPropertyId(long propertyId);

    List<Review> findByPropertyIdOrderByReviewIdAsc(long propertyId);

    @Query("select avg(r.rating) from Review r where r.propertyId = :propertyId")
    Double findAverageRatingByPropertyId(@Param("propertyId") long propertyId);
}
