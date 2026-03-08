package com.kangaromobiles.auth.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.kangaromobiles.auth.projection.UserRoleProjection;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtProperties jwtProperties;

	// Returns the signing key used to sign and verify JWT tokens
	private SecretKey getKey() {
		return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
	}

	// Generates a JWT access token for the authenticated username
	public String generateToken(UserRoleProjection user) {
		return Jwts.builder().subject(user.getEmail()).claim("userId", user.getUserId())
				.claim("roleId", user.getRoleId()).claim("firstName", user.getFirstName())
				.claim("lastName", user.getLastName()).claim("business", user.getBusinessName())
				.claim("mobile", user.getMobile()).claim("status", user.getStatus()).issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiration())).signWith(getKey())
				.compact();
	}

	// Extracts the username (subject) from the JWT token
	public String extractUsername(String token) {
		return extractClaims(token).getSubject();
	}

	// Validates token by checking username match and expiration
	public boolean isTokenValid(String token, String username) {

		return username.equals(extractUsername(token)) && !isTokenExpired(token);
	}

	// Checks whether the JWT token has expired
	private boolean isTokenExpired(String token) {

		Date expiration = extractClaims(token).getExpiration();
		return expiration.before(new Date());
	}

	// Parses the JWT token and returns all claims
	private Claims extractClaims(String token) {
		return Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload();
	}
}