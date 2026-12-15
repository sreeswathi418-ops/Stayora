package com.stayora.repository;

import com.stayora.entity.WishList;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishListRepository extends JpaRepository<WishList, Long> {
    Optional<WishList> findByUserIdAndPropertyId(long userId, long propertyId);
    List<WishList> findAllByUserId(long userId);
    long deleteByUserIdAndPropertyId(long userId, long propertyId);
}

