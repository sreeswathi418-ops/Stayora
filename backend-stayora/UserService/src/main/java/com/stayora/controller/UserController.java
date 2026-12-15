package com.stayora.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stayora.dto.UserRequest;
import com.stayora.dto.UserResponse;
import com.stayora.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {
	
	@Autowired
	private UserService service;
	
	
	@GetMapping("/")
	String home() {
		return "User Service Project";
	}
	@GetMapping("/login")
	public ResponseEntity<UserResponse> login(@RequestBody UserRequest request){
		UserResponse response = service.login(request);
		return ResponseEntity.ok().body(response);
	}

	@GetMapping("/addUser")
	public ResponseEntity<UserResponse> addUser(@RequestBody UserRequest request){
		UserResponse response = service.addUser(request);
		return ResponseEntity.ok().body(response);
	}
	@GetMapping("/findUserById")
	public ResponseEntity<UserResponse> findUserByUserId(@PathVariable long id){
		UserResponse response = service.findUserById(id);
		return ResponseEntity.ok().body(response);
	}
	@GetMapping("/updateUserByUserId")
	public ResponseEntity<UserResponse> updateUserByUserId(@RequestBody UserRequest request, @PathVariable long id){
		UserResponse response = service.updateUserByUserId(request, id);
		return ResponseEntity.ok().body(response);
	}
	@GetMapping("/displayUsers")
	public ResponseEntity<?> displayUsers(){
		try {
		List<UserResponse> response = service.displayUsers();
		return ResponseEntity.ok().body(response);
		}
		catch(RuntimeException e){
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	@GetMapping("/deleteUserByUserId")
	public ResponseEntity<String> deleteUserByUserId(@PathVariable long id){
		service.deleteUserByUserId(id);
		return ResponseEntity.ok().body("deleted the user!");
	}
	

}
