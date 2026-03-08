package com.kangaromobiles.auth.service;

import com.kangaromobiles.auth.entity.RefreshToken;
import com.kangaromobiles.auth.entity.User;

public interface RefreshTokenService {

	String createRefreshToken(User user);

	RefreshToken verifyRefreshToken(String refreshToken);

}
