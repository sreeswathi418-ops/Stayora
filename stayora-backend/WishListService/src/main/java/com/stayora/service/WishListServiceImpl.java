package com.stayora.service;

import com.stayora.entity.WishList;
import com.stayora.repository.WishListRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class WishListServiceImpl implements WishListService {
    private final WishListRepository wishListRepository;

    @Override
    @Transactional(readOnly = true)
    public WishList getWishList(long userId, long propertyId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishList> getWishListsByUserId(long userId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    @Transactional
    public WishList likeProperty(long userId, long propertyId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    @Transactional
    public void removeLike(long userId, long propertyId) {
        // TODO: implement.
    }
}

