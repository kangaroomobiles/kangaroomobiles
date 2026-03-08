package com.kangaromobiles.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AuthResponseDto extends BaseResponce {

	private String accessToken;
	private String refreshToken;
	private String tokenType;
	private Long expiresIn;
	
	
	public static AuthResponseDto success(String accessToken, String refreshToken) {
		return AuthResponseDto.builder().success(true).message("Login successful").accessToken(accessToken)
				.refreshToken(refreshToken).tokenType("Bearer").expiresIn(900L).build();
	}

	public static AuthResponseDto failure(String message) {
		return AuthResponseDto.builder().success(false).message(message).build();
	}
}
