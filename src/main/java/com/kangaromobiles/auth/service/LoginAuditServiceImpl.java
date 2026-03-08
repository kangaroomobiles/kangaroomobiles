package com.kangaromobiles.auth.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.kangaromobiles.auth.entity.LoginAudit;
import com.kangaromobiles.auth.repository.LoginAuditRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginAuditServiceImpl implements LoginAuditService {

	private final LoginAuditRepository loginAuditRepository;

	/**
	 * Records login attempt information in login_audit table.
	 *
	 * @param userId    user ID if authentication succeeded, otherwise null
	 * @param ipAddress client IP address
	 * @param device    device / browser information (User-Agent)
	 * @param status    login result (SUCCESS / FAILED)
	 */
	public void recordLogin(Long userId, String ipAddress, String device, String status) {

		LoginAudit audit = LoginAudit.builder().userId(userId).loginTime(LocalDateTime.now()).ipAddress(ipAddress)
				.device(device).status(status).build();

		loginAuditRepository.save(audit);
	}
}
