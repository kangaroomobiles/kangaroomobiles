package com.kangaromobiles.auth.service;

public interface LoginAuditService {

	void recordLogin(Long id, String ipAddress, String device, String status);

}
