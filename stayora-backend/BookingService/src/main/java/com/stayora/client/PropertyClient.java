package com.stayora.client;

import com.stayora.dto.PropertyAvailabilityResponse;
import com.stayora.dto.AvailabilityReservationRequest;
import com.stayora.configuration.FeignAuthForwardingConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "PropertyService", url = "${property.service.url:http://localhost:8092}",
        configuration = FeignAuthForwardingConfig.class)
public interface PropertyClient {
    @GetMapping("/properties/{propertyId}/availability")
    PropertyAvailabilityResponse getProperty(@PathVariable("propertyId") long propertyId);

    @PostMapping("/properties/{propertyId}/availability/reserve")
    Long reserveAvailability(@PathVariable("propertyId") long propertyId,
            @RequestBody AvailabilityReservationRequest request);

    @PostMapping("/properties/{propertyId}/availability/release")
    void releaseAvailability(@PathVariable("propertyId") long propertyId,
            @RequestParam("reservationId") long reservationId);
}
