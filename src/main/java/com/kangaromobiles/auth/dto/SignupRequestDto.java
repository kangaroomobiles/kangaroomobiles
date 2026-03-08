package com.kangaromobiles.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SignupRequestDto {

	@NotBlank
	private String firstName;

	private String lastName;

	private String businessName;

	@Email
	@NotBlank
	private String email;

	@NotBlank
	private String mobile;

	@NotBlank
	private String password;
}
