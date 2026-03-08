package com.kangaromobiles.auth.entity;

import java.time.LocalDateTime;

import com.kangaromobiles.auth.dto.SignupRequestDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String firstName;

	private String lastName;

	private String businessName;

	private String email;

	private String mobileNumber;

	@Column(name = "password_hash")
	private String passwordHash;

	private String status;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	public static User addNewUser(SignupRequestDto request, String password) {
		return User.builder().firstName(request.getFirstName()) // Set user's first name
				.lastName(request.getLastName()) // Set user's last name
				.businessName(request.getBusinessName()) // Set business/shop name
				.email(request.getEmail()) // Set login email
				.mobileNumber(request.getMobile()) // Set mobile number
				.passwordHash(password) // Encrypt password
				.status("ACTIVE") // Set account status
				.build();
	}
}
