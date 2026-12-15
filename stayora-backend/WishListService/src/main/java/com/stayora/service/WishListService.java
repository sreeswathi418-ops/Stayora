package com.stayora.service;

import com.stayora.entity.WishList;
import java.util.List;

public interface WishListService {
    WishList getWishList(long userId, long propertyId);
    List<WishList> getWishListsByUserId(long userId);
    WishList likeProperty(long userId, long propertyId);
    void removeLike(long userId, long propertyId);
}

