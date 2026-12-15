package com.stayora.dto;

import com.stayora.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
		
	private String username;
	
	private String contact;
	
	private String password;
	
	private Role role;

	private String url;

}
