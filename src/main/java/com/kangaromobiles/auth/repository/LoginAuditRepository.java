package com.kangaromobiles.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kangaromobiles.auth.entity.LoginAudit;

public interface LoginAuditRepository extends JpaRepository<LoginAudit, Long> {

}
