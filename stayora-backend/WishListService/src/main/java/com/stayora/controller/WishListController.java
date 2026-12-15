package com.stayora.controller;

import com.stayora.entity.WishList;
import com.stayora.security.AuthenticatedUser;
import com.stayora.service.WishListService;
import com.stayora.dto.LikedRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173",
        "http://localhost:5174", "http://127.0.0.1:5174"})
@RequestMapping("/wish")
@RequiredArgsConstructor
public class WishListController {
    private final WishListService wishListService;

    @GetMapping("/{userId}")
    public ResponseEntity<List<WishList>> getWishListsByUserId(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PathVariable long userId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("/{userId}/{propertyId}")
    public ResponseEntity<WishList> getWishList(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PathVariable long userId,
            @PathVariable long propertyId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @PostMapping("/liked")
    public ResponseEntity<WishList> likeProperty(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestBody LikedRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @DeleteMapping("/liked/{userId}/{propertyId}")
    public ResponseEntity<Void> removeLike(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PathVariable long userId,
            @PathVariable long propertyId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}

