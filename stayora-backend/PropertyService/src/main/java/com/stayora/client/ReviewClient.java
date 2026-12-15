package com.stayora.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ReviewService")
public interface ReviewClient {
    @GetMapping("/reviews/getavgratingbyid/{propertyId}")
    Double getAverageRatingByPropertyId(@PathVariable("propertyId") long propertyId);
}
