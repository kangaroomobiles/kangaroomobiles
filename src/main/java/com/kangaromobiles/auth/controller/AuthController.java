package com.kangaromobiles.auth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kangaromobiles.auth.dto.AuthResponseDto;
import com.kangaromobiles.auth.dto.LoginRequestDto;
import com.kangaromobiles.auth.dto.RefreshRequestDto;
import com.kangaromobiles.auth.dto.SignupRequestDto;
import com.kangaromobiles.auth.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;

import static com.kangaromobiles.auth.config.RestEndPointConfig.AUTH;
import static com.kangaromobiles.auth.config.RestEndPointConfig.LOGIN;
import static com.kangaromobiles.auth.config.RestEndPointConfig.REFRESH;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AUTH)
@RequiredArgsConstructor
public class AuthController {

	private static final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final AuthService authService;

	@PostMapping(LOGIN)
	@Operation(summary = "Authenticate user and return JWT token")
	public ResponseEntity<AuthResponseDto> login(@RequestBody LoginRequestDto request, HttpServletRequest httpRequest) {

		log.info("Login request received for email={}", request.getEmail());

		String ipAddress = httpRequest.getRemoteAddr();
		String device = httpRequest.getHeader("User-Agent");

		AuthResponseDto response = authService.login(request, ipAddress, device);

		log.info("Login successful for email={}", request.getEmail());

		return ResponseEntity.ok(response);
	}

	@PostMapping(REFRESH)
	@Operation(summary = "Refresh access token using refresh token")
	public ResponseEntity<AuthResponseDto> refresh(@RequestBody RefreshRequestDto request) {

		log.info("Refresh token request received");

		AuthResponseDto response = authService.refreshToken(request);

		log.info("Access token refreshed successfully");

		return ResponseEntity.ok(response);
	}

	@PostMapping("/signup")
	@Operation(summary = "Register new user account")
	public ResponseEntity<String> signup(@RequestBody SignupRequestDto request) {

		log.info("Signup request received email={} mobile={}", request.getEmail(), request.getMobile());

		authService.signup(request);
		
		log.info("User registered successfully email={}", request.getEmail());
		
		return ResponseEntity.ok("User registered successfully");
	}
}
