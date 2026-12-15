package com.stayora.dto;

import com.stayora.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@Data
@AllArgsConstructor
public class UserResponse {
	
	private long id;
	
	private String username;
	
	private String contact;
	
	private Role role;
	
	private String url;
	
	private String token;
}
