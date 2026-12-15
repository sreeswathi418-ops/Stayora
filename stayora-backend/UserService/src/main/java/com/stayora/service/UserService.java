package com.stayora.service;

import com.stayora.dto.UserRequest;
import com.stayora.dto.UserResponse;
import com.stayora.dto.LoginRequest;
import com.stayora.dto.LoginResponse;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    LoginResponse login(LoginRequest request);

    String deleteUserById(long userId);

    UserResponse addUser(UserRequest userRequest);

    UserResponse searchUserById(long userId);

    UserResponse updateUserById(long userId, UserRequest userRequest);

    String uploadProfilePhoto(long userId, MultipartFile image);
}
