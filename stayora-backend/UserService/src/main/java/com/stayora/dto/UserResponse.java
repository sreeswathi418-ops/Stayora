package com.stayora.dto;

import com.stayora.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {

    private long userId;
    private String name;
    private String email;
    private String contact;
    private Role role;
    private String profilePhotoUrl;
}
