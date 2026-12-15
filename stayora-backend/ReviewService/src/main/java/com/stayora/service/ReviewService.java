package com.stayora.service;

import com.stayora.entity.Review;
import java.util.List;

public interface ReviewService {
    Review getReviewById(long reviewId);
    double getAverageRatingByPropertyId(long propertyId);
    long getReviewCountByPropertyId(long propertyId);
    List<Review> getReviewsByPropertyId(long propertyId);
}
