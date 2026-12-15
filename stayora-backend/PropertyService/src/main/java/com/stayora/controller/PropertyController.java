package com.stayora.controller;

import com.stayora.dto.PropertyResponse;
import com.stayora.dto.PropertyAvailabilityResponse;
import com.stayora.dto.AvailabilityReservationRequest;
import com.stayora.entity.PropertyImage;
import java.util.List;
import com.stayora.service.PropertyService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.http.MediaType;
import io.jsonwebtoken.Claims;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173",
        "http://localhost:5174", "http://127.0.0.1:5174"})
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @PostMapping(value = "/addProperty", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PropertyResponse> addProperty(@RequestPart("property") com.stayora.entity.Property property,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            Authentication authentication) {
        Claims claims = (Claims) authentication.getCredentials();
        String role = claims.get("role", String.class);
        if ("HOST".equals(role) || "ROLE_HOST".equals(role)) {
            property.setHostId(claims.get("userId", Number.class).longValue());
            property.setHostName(authentication.getName());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyService.addProperty(property, images, authentication.getName()));
    }

    @GetMapping("/getpropertiesbycountry")
    @SecurityRequirements
    public ResponseEntity<List<PropertyResponse>> getPropertiesByCountry(@RequestParam("country") String country) {
        return ResponseEntity.ok(propertyService.getPropertiesByCountry(country));
    }

    @GetMapping("/getpropertiesbycountry/{country}")
    @SecurityRequirements
    public ResponseEntity<List<PropertyResponse>> getPropertiesByCountryName(@PathVariable("country") String country) {
        return ResponseEntity.ok(propertyService.getPropertiesByCountry(country));
    }

    @GetMapping("/search")
    @SecurityRequirements
    public ResponseEntity<List<PropertyResponse>> searchProperties(@RequestParam("query") String query) {
        return ResponseEntity.ok(propertyService.searchProperties(query));
    }

    @GetMapping("/getimagebyid/{imageId}")
    @SecurityRequirements
    public ResponseEntity<PropertyImage> getImageById(@PathVariable("imageId") long imageId) {
        return ResponseEntity.ok(propertyService.getImageById(imageId));
    }

    @GetMapping("/getallimagesbypropertyid/{propertyId}")
    @SecurityRequirements
    public ResponseEntity<List<PropertyImage>> getAllImagesByPropertyId(@PathVariable("propertyId") long propertyId) {
        return ResponseEntity.ok(propertyService.getAllImagesByPropertyId(propertyId));
    }

    @GetMapping({"/displaypropertybyid/{propertyId}", "/getpropertybyid/{propertyId}"})
    @SecurityRequirements
    public ResponseEntity<PropertyResponse> displayPropertyById(@PathVariable("propertyId") long propertyId) {
        return ResponseEntity.ok(propertyService.displayPropertyById(propertyId));
    }

    @GetMapping("/{propertyId}/availability")
    @SecurityRequirements
    public ResponseEntity<PropertyAvailabilityResponse> getPropertyAvailability(
            @PathVariable("propertyId") long propertyId) {
        return ResponseEntity.ok(propertyService.getPropertyAvailability(propertyId));
    }

    @PostMapping("/{propertyId}/availability/reserve")
    public ResponseEntity<Long> reserveAvailability(@PathVariable("propertyId") long propertyId,
            @RequestBody AvailabilityReservationRequest request) {
        Long reservationId = propertyService.reserveAvailability(propertyId, request.getGuestsCount(),
                request.getCheckIn(), request.getCheckOut());
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationId);
    }

    @PostMapping("/{propertyId}/availability/release")
    public ResponseEntity<Void> releaseAvailability(@PathVariable("propertyId") long propertyId,
            @RequestParam("reservationId") long reservationId) {
        propertyService.releaseAvailability(propertyId, reservationId);
        return ResponseEntity.noContent().build();
    }

}
