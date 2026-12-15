package com.stayora.service;

import com.stayora.client.ReviewClient;
import com.stayora.entity.Property;
import com.stayora.entity.PropertyImage;
import java.util.List;
import com.stayora.repository.PropertyRepository;
import com.stayora.repository.PropertyImageRepository;
import com.stayora.repository.AvailabilityReservationRepository;
import feign.FeignException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PropertyRatingTest {
    private final PropertyRepository properties = mock(PropertyRepository.class);
    private final ReviewClient reviews = mock(ReviewClient.class);
    private final PropertyImageRepository images = mock(PropertyImageRepository.class);
    private final AvailabilityReservationRepository availabilityReservations =
            mock(AvailabilityReservationRepository.class);
    private final PropertyServiceImpl service = new PropertyServiceImpl(
            properties, images, reviews, availabilityReservations);

    private void givenProperty() {
        when(properties.findById(1L)).thenReturn(Optional.of(new Property(
                1, "Main Road", "Hyderabad", 3, "Host", 1000, "Home", "India", "Description", 5,
                4, 2, 1, List.of("Wi-Fi", "Parking"))));
    }

    @Test
    void propertyIncludesRemoteAverageAndOriginalFields() {
        givenProperty();
        when(reviews.getAverageRatingByPropertyId(1)).thenReturn(4.5);
        when(images.findByPropertyIdInOrderByImageIdAsc(List.of(1L))).thenReturn(List.of(
                new PropertyImage(51, 1, "https://example.com/first.jpg"),
                new PropertyImage(101, 1, "https://example.com/second.jpg")));
        var result = service.displayPropertyById(1);
        assertEquals(4.5, result.getAverageRating());
        assertEquals("Home", result.getPropertyName());
        assertEquals("Main Road", result.getAddress());
        assertEquals("India", result.getCountry());
        assertEquals(3L, result.getHostId());
        assertEquals(1000, result.getPrice());
        assertEquals("Description", result.getDescription());
        assertEquals(5, result.getAvailability());
        assertEquals(4, result.getGuestsAllowed());
        assertEquals(2, result.getBedsAllowed());
        assertEquals(1, result.getBathrooms());
        assertEquals(List.of("Wi-Fi", "Parking"), result.getAdditionalFacilities());
        assertEquals(List.of("https://example.com/first.jpg", "https://example.com/second.jpg"),
                result.getImageUrls());
    }

    @Test
    void noReviewsReturnsPropertyWithNullAverage() {
        givenProperty();
        when(reviews.getAverageRatingByPropertyId(1)).thenThrow(mock(FeignException.NotFound.class));
        assertNull(service.displayPropertyById(1).getAverageRating());
        assertEquals(List.of(), service.displayPropertyById(1).getImageUrls());
    }

    @Test
    void countrySearchAttachesEachPropertysOwnRatingAndImages() {
        var first = new Property(2, "Road A", "City A", 3, "Host A", 1000, "Home A", "India", "A", 3,
                6, 3, 2, List.of("Pool"));
        var second = new Property(3, "Road B", "City B", 4, "Host B", 2000, "Home B", "India", "B", 0,
                2, 1, 1, List.of());
        when(properties.findByCountryIgnoreCaseOrderByPropertyIdAsc("india"))
                .thenReturn(List.of(first, second));
        when(images.findByPropertyIdInOrderByImageIdAsc(List.of(2L, 3L))).thenReturn(List.of(
                new PropertyImage(51, 3, "https://example.com/b.jpg"),
                new PropertyImage(101, 2, "https://example.com/a.jpg")));
        when(reviews.getAverageRatingByPropertyId(2)).thenReturn(4.5);
        when(reviews.getAverageRatingByPropertyId(3)).thenThrow(mock(FeignException.NotFound.class));

        var result = service.getPropertiesByCountry(" india ");

        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).getPropertyId());
        assertEquals(3, result.get(0).getAvailability());
        assertEquals(6, result.get(0).getGuestsAllowed());
        assertEquals(List.of("Pool"), result.get(0).getAdditionalFacilities());
        assertEquals(4.5, result.get(0).getAverageRating());
        assertEquals(List.of("https://example.com/a.jpg"), result.get(0).getImageUrls());
        assertEquals(3L, result.get(1).getPropertyId());
        assertEquals(0, result.get(1).getAvailability());
        assertEquals(List.of(), result.get(1).getAdditionalFacilities());
        assertNull(result.get(1).getAverageRating());
        assertEquals(List.of("https://example.com/b.jpg"), result.get(1).getImageUrls());
    }

    @Test
    void unknownCountryReturnsEmptyListWithoutRemoteCalls() {
        assertEquals(List.of(), service.getPropertiesByCountry("Unknown"));
        verifyNoInteractions(images, reviews);
    }

    @Test
    void blankCountryReturnsBadRequest() {
        var error = assertThrows(ResponseStatusException.class, () -> service.getPropertiesByCountry("  "));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(properties, images, reviews);
    }

    @Test
    void missingPropertyDoesNotCallReviews() {
        when(properties.findById(1L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.displayPropertyById(1));
        assertEquals(404, error.getStatusCode().value());
        verifyNoInteractions(reviews);
    }

    @Test
    void unavailableReviewsReturns503() {
        givenProperty();
        when(reviews.getAverageRatingByPropertyId(1)).thenThrow(mock(FeignException.ServiceUnavailable.class));
        var error = assertThrows(ResponseStatusException.class, () -> service.displayPropertyById(1));
        assertEquals(503, error.getStatusCode().value());
    }
}
