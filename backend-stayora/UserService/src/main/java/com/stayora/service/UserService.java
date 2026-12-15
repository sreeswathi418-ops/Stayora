package com.stayora.service;

import java.util.List;

import com.stayora.dto.UserRequest;
import com.stayora.dto.UserResponse;

public interface UserService {
	
	UserResponse login(UserRequest userRequest);
	
	UserResponse addUser(UserRequest request);
	
	UserResponse findUserById(long id);
	
	UserResponse updateUserByUserId(UserRequest request, long id);
	
	List<UserResponse> displayUsers();
	
	void deleteUserByUserId(long id);

}
