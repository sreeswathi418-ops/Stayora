package com.stayora.service;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.stayora.dto.UserRequest;
import com.stayora.dto.UserResponse;
import com.stayora.entity.User;
import com.stayora.repository.UserRepository;

public class UserServiceImpl implements UserService{
	
	@Autowired
	private UserRepository repo;
	@Override
	public UserResponse login() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public UserResponse addUser(UserRequest request) {
		// TODO Auto-generated method stub
		User user = User.builder()
						.username(request.getUsername())
						.password(request.getPassword())
						.contact(request.getContact())
						.role(request.getRole()).build();
		User x = repo.save(user);
		return mapToResponse(x);
	}

	@Override
	public UserResponse findUserById(long id) {
		// TODO Auto-generated method stub
		return mapToResponse(repo.findById(id).orElseThrow(()->new RuntimeException("User Not Found!")));
	}

	@Override
	public UserResponse updateUserByUserId(UserRequest request, long id) {
		// TODO Auto-generated method stub
		User user = repo.findById(id).orElseThrow(() -> new RuntimeException("No User Found!"));
		user.setUsername(request.getUsername());
		user.setContact(request.getContact());
		user.setPassword(request.getPassword());
		user.setUrl(request.getUrl());
		
		User x = repo.save(user);
		
		return mapToResponse(user);
	}

	@Override
	public List<UserResponse> displayUsers() {
		// TODO Auto-generated method stub
		return repo.findAll()
					.stream()
					.map(user -> mapToResponse(user))
					.toList();
	}

	
	public UserResponse mapToResponse(User user) {
		return UserResponse.builder()
							.id(user.getId())
							.username(user.getUsername())
							.contact(user.getContact())
							.role(user.getRole())
							.url(user.getUrl())
							.build();
	}

	@Override
	public void deleteUserByUserId(long id) {
		// TODO Auto-generated method stub
		User user = repo.findById(id).orElseThrow();
		repo.delete(user);

	}

}
