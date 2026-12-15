package com.stayora.controller;

import com.stayora.entity.Review;
import java.util.List;
import com.stayora.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173",
        "http://localhost:5174", "http://127.0.0.1:5174"})
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping("/getreviewcountbypropertyid/{propertyId}")
    @SecurityRequirements
    public ResponseEntity<Long> getReviewCountByPropertyId(@PathVariable("propertyId") long propertyId) {
        return ResponseEntity.ok(reviewService.getReviewCountByPropertyId(propertyId));
    }

    @GetMapping("/getreviewsbypropertyid/{propertyId}")
    @SecurityRequirements
    public ResponseEntity<List<Review>> getReviewsByPropertyId(@PathVariable("propertyId") long propertyId) {
        return ResponseEntity.ok(reviewService.getReviewsByPropertyId(propertyId));
    }

    @GetMapping("/getreviewbyid/{reviewId}")
    @SecurityRequirements
    public ResponseEntity<Review> getReviewById(@PathVariable("reviewId") long reviewId) {
        return ResponseEntity.ok(reviewService.getReviewById(reviewId));
    }

    @GetMapping("/getavgratingbyid/{propertyId}")
    @SecurityRequirements
    public ResponseEntity<Double> getAverageRatingByPropertyId(@PathVariable("propertyId") long propertyId) {
        return ResponseEntity.ok(reviewService.getAverageRatingByPropertyId(propertyId));
    }
}
