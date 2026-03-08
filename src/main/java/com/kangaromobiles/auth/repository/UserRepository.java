package com.kangaromobiles.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.kangaromobiles.auth.entity.User;
import com.kangaromobiles.auth.projection.UserRoleProjection;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	// Check if user exists by email
	boolean existsByEmail(String email);

	@Query(value = """
			SELECT
			    u.id AS userId,
			    u.first_name AS firstName,
			    u.last_name AS lastName,
			    u.business_name AS businessName,
			    u.email AS email,
			    u.mobile_number AS mobile,
			    ur.role_id AS roleId,
			    u.status AS status
			FROM users u
			JOIN user_roles ur ON u.id = ur.user_id
			WHERE u.email = :email""", nativeQuery = true)
	UserRoleProjection findUserWithRolesByEmail(String email);
}
