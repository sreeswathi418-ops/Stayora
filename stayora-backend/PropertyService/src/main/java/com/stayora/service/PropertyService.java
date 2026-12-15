package com.stayora.service;

import com.stayora.dto.PropertyResponse;
import com.stayora.dto.PropertyAvailabilityResponse;
import java.time.LocalDate;
import com.stayora.entity.PropertyImage;
import java.util.List;
import com.stayora.entity.Property;
import org.springframework.web.multipart.MultipartFile;

public interface PropertyService {

    PropertyImage getImageById(long imageId);

    List<PropertyImage> getAllImagesByPropertyId(long propertyId);

    PropertyResponse displayPropertyById(long propertyId);

    PropertyAvailabilityResponse getPropertyAvailability(long propertyId);

    Long reserveAvailability(long propertyId, int guestsCount, LocalDate checkIn, LocalDate checkOut);

    void releaseAvailability(long propertyId, long reservationId);
    
    List<PropertyResponse> getPropertiesByCountry(String country);

    List<PropertyResponse> searchProperties(String query);

    PropertyResponse addProperty(Property property, List<MultipartFile> images, String createdBy);

}
