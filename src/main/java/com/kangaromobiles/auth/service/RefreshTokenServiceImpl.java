package com.kangaromobiles.auth.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.kangaromobiles.auth.entity.RefreshToken;
import com.kangaromobiles.auth.entity.User;
import com.kangaromobiles.auth.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;

	private static final long REFRESH_TOKEN_EXPIRY_DAYS = 7;

	public String createRefreshToken(User user) {

		RefreshToken refreshToken = RefreshToken.builder().userId(user.getId()).token(UUID.randomUUID().toString())
				.expiryDate(LocalDateTime.now().plusDays(REFRESH_TOKEN_EXPIRY_DAYS)).revoked(false).build();

		refreshTokenRepository.save(refreshToken);

		return refreshToken.getToken();
	}

	public RefreshToken verifyRefreshToken(String token) {

		RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
				.orElseThrow(() -> new RuntimeException("Refresh token not found"));

		if (refreshToken.isRevoked()) {
			throw new RuntimeException("Refresh token revoked");
		}

		if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("Refresh token expired");
		}

		return refreshToken;
	}

}
