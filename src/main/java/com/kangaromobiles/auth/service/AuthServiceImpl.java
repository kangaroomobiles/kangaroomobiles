package com.kangaromobiles.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kangaromobiles.auth.dto.AuthResponseDto;
import com.kangaromobiles.auth.dto.LoginRequestDto;
import com.kangaromobiles.auth.dto.RefreshRequestDto;
import com.kangaromobiles.auth.dto.SignupRequestDto;
import com.kangaromobiles.auth.entity.RefreshToken;
import com.kangaromobiles.auth.entity.Role;
import com.kangaromobiles.auth.entity.User;
import com.kangaromobiles.auth.entity.UserRole;
import com.kangaromobiles.auth.projection.UserRoleProjection;
import com.kangaromobiles.auth.repository.RoleRepository;
import com.kangaromobiles.auth.repository.UserRepository;
import com.kangaromobiles.auth.repository.UserRoleRepository;
import com.kangaromobiles.auth.security.JwtService;

import lombok.RequiredArgsConstructor;

import static com.kangaromobiles.auth.constants.GenericConstants.RETAILER;;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private final UserRepository userRepository;
	private final LoginAuditService loginAuditService;
	private final PasswordEncoder passwordEncoder;
	private final UserRoleRepository userRoleRepository;
	private final RoleRepository roleRepository;

	/**
	 * Authenticates a user and generates authentication tokens.
	 *
	 * @param request   Login request containing user credentials (email and
	 *                  password)
	 * @param ipAddress IP address of the client making the login request
	 * @param device    Device or browser information from the request header
	 *                  (User-Agent)
	 *
	 * @return AuthResponseDto containing access token, refresh token, token type,
	 *         and token expiration information
	 */
	@Override
	public AuthResponseDto login(LoginRequestDto request, String ipAddress, String device) {

		log.info("Login attempt for email={} ip={}", request.getEmail(), ipAddress);

		try {

			// Authenticate user credentials using Spring Security
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

			// Fetch user from database
			User user = userRepository.findByEmail(request.getEmail())
					.orElseThrow(() -> new RuntimeException("User not found"));

			// Fetch user with roles for JWT claims
			UserRoleProjection userWithRolesByEmail = userRepository.findUserWithRolesByEmail(request.getEmail());

			// Generate access token
			String accessToken = jwtService.generateToken(userWithRolesByEmail);

			// Create refresh token and persist it
			String refreshToken = refreshTokenService.createRefreshToken(user);

			// Record successful login audit
			loginAuditService.recordLogin(user.getId(), ipAddress, device, "SUCCESS");

			log.info("Login successful for userId={}", user.getId());

			// Build authentication response
			return AuthResponseDto.success(accessToken, refreshToken);

		} catch (Exception ex) {

			log.warn("Login failed for email={} ip={}", request.getEmail(), ipAddress);

			// Record failed login audit
			loginAuditService.recordLogin(null, ipAddress, device, "FAILED");

			throw ex;
		}
	}

	/**
	 * Generates a new access token using a valid refresh token.
	 *
	 * @param request refresh request containing refresh token
	 * @return AuthResponseDto containing newly generated access token
	 */
	@Override
	public AuthResponseDto refreshToken(RefreshRequestDto request) {

		log.info("Refresh token request received");

		// Verify refresh token validity
		RefreshToken token = refreshTokenService.verifyRefreshToken(request.getRefreshToken());

		// Fetch user associated with the refresh token
		User user = userRepository.findById(token.getUserId()).orElseThrow(() -> {
			log.error("User not found for refresh token");
			return new RuntimeException("User not found");
		});

		// Fetch user roles for JWT generation
		UserRoleProjection userWithRolesByEmail = userRepository.findUserWithRolesByEmail(user.getEmail());

		// Generate new access token
		String accessToken = jwtService.generateToken(userWithRolesByEmail);

		log.info("Access token refreshed for userId={}", user.getId());

		// Return new access token
		return AuthResponseDto.success(accessToken, request.getRefreshToken());
	}

	/**
	 * Registers a new user, encrypts password and assigns default role.
	 */
	@Override
	public void signup(SignupRequestDto request) {

		log.info("Processing signup request email={}", request.getEmail());

		// Check if user email already exists
		if (userRepository.existsByEmail(request.getEmail())) {
			log.warn("Signup failed - email already exists email={}", request.getEmail());
			throw new RuntimeException("Email already registered");
		}

		// Build user entity using builder pattern
		User user = User.addNewUser(request, passwordEncoder.encode(request.getPassword()));

		// Save user record in database
		userRepository.save(user);

		// Assign default role to newly registered user
		assignDefaultRole(user);

		log.info("User registered successfully userId={} email={}", user.getId(), user.getEmail());
	}

	/**
	 * Assigns default RETAILER role to newly created user.
	 */
	private void assignDefaultRole(User user) {

		// Fetch default role
		Role role = roleRepository.findByRoleName(RETAILER)
				.orElseThrow(() -> new RuntimeException("Default role not found"));

		// Create user-role mapping
		UserRole userRole = UserRole.addUserRole(user, role);

		// Save mapping
		userRoleRepository.save(userRole);
	}

}
