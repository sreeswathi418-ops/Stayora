package com.stayora.service;

import com.stayora.entity.Property;
import com.stayora.dto.PropertyResponse;
import com.stayora.dto.PropertyAvailabilityResponse;
import com.stayora.client.ReviewClient;
import feign.FeignException;
import com.stayora.entity.PropertyImage;
import com.stayora.entity.AvailabilityReservation;
import com.stayora.repository.AvailabilityReservationRepository;
import com.stayora.repository.PropertyImageRepository;
import java.util.List;
import java.util.stream.Collectors;
import com.stayora.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PropertyServiceImpl implements PropertyService {
    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final ReviewClient reviewClient;
    private final AvailabilityReservationRepository availabilityReservationRepository;
    @Value("${cloudinary.cloud-name:}")
    private String cloudName;
    @Value("${cloudinary.api-key:}")
    private String cloudApiKey;
    @Value("${cloudinary.api-secret:}")
    private String cloudApiSecret;

    @Override
    @Transactional
    public PropertyResponse addProperty(Property property, List<MultipartFile> images, String createdBy) {
        if (property == null || property.getPropertyName() == null || property.getPropertyName().isBlank()
                || property.getAddress() == null || property.getAddress().isBlank()
                || property.getCity() == null || property.getCity().isBlank()
                || property.getDescription() == null || property.getDescription().isBlank()
                || property.getPrice() < 0 || property.getGuestsAllowed() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Required property details are missing or invalid");
        }
        if (images == null || images.isEmpty() || images.stream().allMatch(MultipartFile::isEmpty)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload at least one property image");
        }
        if (images.size() > 20) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload at most 20 images");
        for (MultipartFile image : images) {
            if (image.isEmpty() || image.getSize() > 10L * 1024 * 1024 || image.getContentType() == null
                    || !image.getContentType().toLowerCase().startsWith("image/")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each upload must be an image under 10 MB");
            }
        }
        try {
            if (property.getPropertyId() <= 0) {
                property.setPropertyId(propertyRepository.findAll().stream().mapToLong(Property::getPropertyId).max().orElse(0) + 1);
            }
            if (property.getHostId() <= 0) property.setHostId(property.getPropertyId());
            if (property.getHostName() == null || property.getHostName().isBlank()) property.setHostName(createdBy);
            if (propertyRepository.existsById(property.getPropertyId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Property ID already exists");
            }
            if (property.getAdditionalFacilities() == null) property.setAdditionalFacilities(List.of());
            Property saved = propertyRepository.save(property);
            if (cloudName.isBlank() || cloudApiKey.isBlank() || cloudApiSecret.isBlank()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Cloudinary is not configured. Set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, and CLOUDINARY_API_SECRET.");
            }
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName, "api_key", cloudApiKey, "api_secret", cloudApiSecret, "secure", true));
            for (MultipartFile image : images) {
                if (image.isEmpty()) continue;
                Map<?, ?> uploadResult = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.asMap(
                        "folder", "stayora/properties/" + saved.getPropertyId(),
                        "resource_type", "image"));
                Object secureUrl = uploadResult.get("secure_url");
                if (!(secureUrl instanceof String url) || url.isBlank()) {
                    throw new IllegalStateException("Cloudinary upload did not return a secure URL");
                }
                propertyImageRepository.save(new PropertyImage(0, saved.getPropertyId(), url));
            }
            return toResponse(saved, propertyImageRepository.findByPropertyId(saved.getPropertyId()).stream()
                    .map(PropertyImage::getUrl).toList());
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not upload property images to Cloudinary", exception);
        }
    }

    @Override
    public PropertyImage getImageById(long imageId) {
        if (imageId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image ID must be positive");
        }
        return propertyImageRepository.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
    }

    @Override
    public List<PropertyImage> getAllImagesByPropertyId(long propertyId) {
        if (propertyId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Property ID must be positive");
        }
        return propertyImageRepository.findByPropertyId(propertyId);
    }

    @Override
    public PropertyResponse displayPropertyById(long propertyId) {
        if (propertyId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Property ID must be positive");
        }
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found with ID: " + propertyId));

        return enrichProperties(List.of(property)).getFirst();
    }

    @Override
    public PropertyAvailabilityResponse getPropertyAvailability(long propertyId) {
        if (propertyId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Property ID must be positive");
        }
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
        return new PropertyAvailabilityResponse(property.getAvailability(), property.getGuestsAllowed());
    }

    @Override
    @Transactional
    public Long reserveAvailability(long propertyId, int guestsCount, LocalDate checkIn, LocalDate checkOut) {
        if (propertyId <= 0 || guestsCount <= 0 || checkIn == null || checkOut == null
                || !checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid property, guest count, and dates are required");
        }
        Property property = propertyRepository.findByIdForUpdate(propertyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
        if (guestsCount > property.getGuestsAllowed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Guest count exceeds property capacity");
        }
        if (property.getAvailability() <= 0 || availabilityReservationRepository.countOverlappingReservations(
                propertyId, checkIn, checkOut) >= property.getAvailability()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No availability remains for the requested date range");
        }
        AvailabilityReservation reservation = new AvailabilityReservation();
        reservation.setPropertyId(propertyId);
        reservation.setCheckIn(checkIn);
        reservation.setCheckOut(checkOut);
        return availabilityReservationRepository.save(reservation).getReservationId();
    }

    @Override
    @Transactional
    public void releaseAvailability(long propertyId, long reservationId) {
        if (propertyId <= 0 || reservationId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Valid property ID and reservation ID are required");
        }
        availabilityReservationRepository.findById(reservationId).ifPresent(reservation -> {
            if (reservation.getPropertyId() == propertyId) {
                availabilityReservationRepository.delete(reservation);
            }
        });
    }

    @Override
    public List<PropertyResponse> getPropertiesByCountry(String country) {
        if (country == null || country.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Country must not be blank");
        }
        return enrichProperties(propertyRepository.findByCountryIgnoreCaseOrderByPropertyIdAsc(country.trim()));
    }

    @Override
    public List<PropertyResponse> searchProperties(String query) {
        if (query == null || query.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query must not be blank");
        }
        return enrichProperties(propertyRepository.searchByLocationOrName(query.trim()));
    }

    private List<PropertyResponse> enrichProperties(List<Property> properties) {
        if (properties.isEmpty()) {
            return List.of();
        }
        var propertyIds = properties.stream().map(Property::getPropertyId).toList();
        var imagesByProperty = propertyImageRepository.findByPropertyIdInOrderByImageIdAsc(propertyIds)
                .stream().collect(Collectors.groupingBy(PropertyImage::getPropertyId,
                        Collectors.mapping(PropertyImage::getUrl, Collectors.toList())));
        return properties.stream()
                .map(property -> toResponse(property,
                        imagesByProperty.getOrDefault(property.getPropertyId(), List.of())))
                .toList();
    }

    private PropertyResponse toResponse(Property property, List<String> imageUrls) {
        if (property.getAdditionalFacilities() == null) {
            property.setAdditionalFacilities(List.of());
        }
        Double averageRating;
        try {
            averageRating = reviewClient.getAverageRatingByPropertyId(property.getPropertyId());
        } catch (FeignException.NotFound exception) {
            // ReviewService returns 404 when the property has no reviews.
            averageRating = null;
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Review service is unavailable", exception);
        }

        return PropertyResponse.builder()
                .propertyId(property.getPropertyId())
                .address(property.getAddress())
                .city(property.getCity())
                .hostId(property.getHostId())
                .hostName(property.getHostName())
                .price(property.getPrice())
                .propertyName(property.getPropertyName())
                .country(property.getCountry())
                .description(property.getDescription())
                .availability(property.getAvailability())
                .guestsAllowed(property.getGuestsAllowed())
                .bedsAllowed(property.getBedsAllowed())
                .bathrooms(property.getBathrooms())
                .additionalFacilities(List.copyOf(property.getAdditionalFacilities()))
                .averageRating(averageRating)
                .imageUrls(imageUrls)
                .build();
    }

}
