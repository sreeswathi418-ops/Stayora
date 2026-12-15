package com.stayora.service;

import com.stayora.dto.UserRequest;
import com.stayora.dto.UserResponse;
import com.stayora.dto.LoginRequest;
import com.stayora.dto.LoginResponse;
import com.stayora.security.JwtUtil;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import com.stayora.entity.User;
import com.stayora.exception.ResourceNotFoundException;
import com.stayora.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    @Value("${cloudinary.cloud-name:}")
    private String cloudName;
    @Value("${cloudinary.api-key:}")
    private String cloudApiKey;
    @Value("${cloudinary.api-secret:}")
    private String cloudApiSecret;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadCredentialsException("Invalid email or password");
        }

        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(request.getEmail());
        } catch (UsernameNotFoundException exception) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        long userId = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"))
                .getUserId();

        return LoginResponse.builder()
                .token(jwtUtil.generateToken(user, userId))
                .userId(userId)
                .build();
    }

    @Override
    @Transactional
    public String deleteUserById(long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        userRepository.delete(user);
        return "Deleted successfully";
    }

    @Override
    @Transactional
    public UserResponse addUser(UserRequest userRequest) {
        User user = User.builder()
                .name(userRequest.getName())
                .email(userRequest.getEmail())
                .contact(userRequest.getContact())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .role(userRequest.getRole())
                .build();

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public UserResponse searchUserById(long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUserById(long userId, UserRequest userRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (userRequest.getName() != null && !userRequest.getName().isBlank()) {
            user.setName(userRequest.getName());
        }
        if (userRequest.getEmail() != null && !userRequest.getEmail().isBlank()) {
            userRepository.findByEmail(userRequest.getEmail())
                    .filter(existingUser -> existingUser.getUserId() != userId)
                    .ifPresent(existingUser -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
                    });
            user.setEmail(userRequest.getEmail());
        }
        if (userRequest.getContact() != null && !userRequest.getContact().isBlank()) {
            user.setContact(userRequest.getContact());
        }
        if (userRequest.getPassword() != null && !userRequest.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        return mapToResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public String uploadProfilePhoto(long userId, MultipartFile image) {
        if (image == null || image.isEmpty() || image.getSize() > 10L * 1024 * 1024
                || image.getContentType() == null || !image.getContentType().toLowerCase().startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload an image under 10 MB");
        }
        if (cloudName.isBlank() || cloudApiKey.isBlank() || cloudApiSecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Cloudinary is not configured. Set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, and CLOUDINARY_API_SECRET.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        try {
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName, "api_key", cloudApiKey, "api_secret", cloudApiSecret, "secure", true));
            Map<?, ?> result = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.asMap(
                    "folder", "stayora/profiles/" + userId, "resource_type", "image"));
            Object secureUrl = result.get("secure_url");
            if (!(secureUrl instanceof String url) || url.isBlank()) {
                throw new IllegalStateException("Cloudinary upload did not return a secure URL");
            }
            user.setProfilePhotoUrl(url);
            userRepository.save(user);
            return url;
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not upload profile photo to Cloudinary", exception);
        }
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole())
                .profilePhotoUrl(user.getProfilePhotoUrl())
                .build();
    }
}
