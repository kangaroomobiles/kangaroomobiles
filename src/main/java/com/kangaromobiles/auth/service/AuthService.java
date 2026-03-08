package com.kangaromobiles.auth.service;

import com.kangaromobiles.auth.dto.AuthResponseDto;
import com.kangaromobiles.auth.dto.LoginRequestDto;
import com.kangaromobiles.auth.dto.RefreshRequestDto;
import com.kangaromobiles.auth.dto.SignupRequestDto;

public interface AuthService {

	AuthResponseDto login(LoginRequestDto request, String ipAddress, String device);

	AuthResponseDto refreshToken(RefreshRequestDto request);

	void signup(SignupRequestDto request);

}
