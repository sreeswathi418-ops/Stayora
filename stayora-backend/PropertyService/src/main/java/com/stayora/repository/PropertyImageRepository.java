package com.stayora.repository;

import com.stayora.entity.PropertyImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {
    List<PropertyImage> findByPropertyId(long propertyId);
    List<PropertyImage> findByPropertyIdInOrderByImageIdAsc(List<Long> propertyIds);
}
