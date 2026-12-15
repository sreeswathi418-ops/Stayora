package com.stayora.service;

import com.stayora.entity.Review;
import java.util.List;
import com.stayora.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;

    @Override
    public long getReviewCountByPropertyId(long propertyId) {
        return reviewRepository.countByPropertyId(propertyId);
    }

    @Override
    public List<Review> getReviewsByPropertyId(long propertyId) {
        return reviewRepository.findByPropertyIdOrderByReviewIdAsc(propertyId);
    }

    @Override
    public Review getReviewById(long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
    }

    @Override
    public double getAverageRatingByPropertyId(long propertyId) {
        Double average = reviewRepository.findAverageRatingByPropertyId(propertyId);
        if (average == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No reviews for this property");
        }
        return average;
    }
}
