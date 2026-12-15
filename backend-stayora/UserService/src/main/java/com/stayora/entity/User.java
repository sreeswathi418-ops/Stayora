package com.stayora.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumeratedValue;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "users")
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	@Column(name = "userId")
	private long id;
	
	@Column(nullable = false)
	@Email(message = "Invalid E-Mail")
	private String username;
	
	@Pattern(regexp = "^[6-9][0-9]{9}", message = "Inavild Contact Number !")
	private String contact;
	
	@Pattern(regexp = "{10}")
	private String password;
	
	@Enumerated(EnumType.STRING)
	private Role role;
	
	@Column
	private String url;
}
