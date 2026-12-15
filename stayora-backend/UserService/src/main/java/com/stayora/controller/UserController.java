package com.stayora.controller;

import com.stayora.dto.UserRequest;
import com.stayora.dto.UserResponse;
import com.stayora.dto.LoginRequest;
import com.stayora.dto.LoginResponse;
import com.stayora.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173",
        "http://localhost:5174", "http://127.0.0.1:5174"})
@RequestMapping("users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping(value = "/{userId}/profile-photo", consumes = "multipart/form-data")
    public ResponseEntity<String> uploadProfilePhoto(
            @PathVariable long userId,
            @RequestPart("image") MultipartFile image,
            Authentication authentication) {
        UserResponse user = userService.searchUserById(userId);
        boolean isAdminOrHost = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_HOST"));
        if (!isAdminOrHost && !authentication.getName().equals(user.getEmail())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.uploadProfilePhoto(userId, image));
    }
    @PostMapping("/login")
    @SecurityRequirements
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    //protected -- USER
    @DeleteMapping("/deleteUserById/{userId}")
    public ResponseEntity<String> deleteUserById(@PathVariable("userId") long userId) {
        return ResponseEntity.ok(userService.deleteUserById(userId));
    }
    //public
    @PostMapping("/addUser")
    @SecurityRequirements
    public ResponseEntity<UserResponse> addUser(@RequestBody UserRequest userRequest) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    //protected -- ADMIN
    @PostMapping("/searchUserById/{userId}")
    public ResponseEntity<UserResponse> searchUserById(
            @PathVariable("userId") long userId,
            Authentication authentication) {
        UserResponse user = userService.searchUserById(userId);
        boolean isAdminOrHost = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_HOST"));

        if (!isAdminOrHost && !authentication.getName().equals(user.getEmail())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(user);
    }

    @PutMapping("/updateUserById/{userId}")
    public ResponseEntity<UserResponse> updateUserById(
            @PathVariable("userId") long userId,
            @RequestBody UserRequest userRequest,
            Authentication authentication) {
        UserResponse existingUser = userService.searchUserById(userId);
        boolean isAdminOrHost = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_HOST"));

        if (!isAdminOrHost && !authentication.getName().equals(existingUser.getEmail())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.updateUserById(userId, userRequest));
    }
}
