package com.stayora.service;

import com.stayora.entity.Review;
import com.stayora.repository.ReviewRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PropertyReviewsTest {
    private final ReviewRepository repository = mock(ReviewRepository.class);
    private final ReviewService service = new ReviewServiceImpl(repository);

    @Test
    void countUsesRequestedPropertyId() {
        when(repository.countByPropertyId(5L)).thenReturn(3L);
        assertEquals(3L, service.getReviewCountByPropertyId(5L));
        verify(repository).countByPropertyId(5L);
    }

    @Test
    void listReturnsReviewsForRequestedProperty() {
        var reviews = List.of(new Review(1L, 4.5, "Great stay", 5L, "Ananya Rao"),
                new Review(2L, 4.0, "Comfortable", 5L, "James Wilson"));
        when(repository.findByPropertyIdOrderByReviewIdAsc(5L)).thenReturn(reviews);
        assertEquals(reviews, service.getReviewsByPropertyId(5L));
        assertEquals("Ananya Rao", service.getReviewsByPropertyId(5L).getFirst().getReviewerName());
        verify(repository).findByPropertyIdOrderByReviewIdAsc(5L);
    }

    @Test
    void propertyWithoutReviewsReturnsZeroAndEmptyList() {
        when(repository.countByPropertyId(99L)).thenReturn(0L);
        when(repository.findByPropertyIdOrderByReviewIdAsc(99L)).thenReturn(List.of());
        assertEquals(0L, service.getReviewCountByPropertyId(99L));
        assertEquals(List.of(), service.getReviewsByPropertyId(99L));
    }
}
