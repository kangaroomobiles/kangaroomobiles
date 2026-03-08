package com.kangaromobiles.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kangaromobiles.auth.entity.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

}
