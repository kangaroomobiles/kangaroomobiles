
-- Insert default ADMIN role if it does not already exist
INSERT INTO roles (role_name, description)
SELECT 'ADMIN', 'System administrator'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE role_name = 'ADMIN'
);


INSERT INTO roles (role_name, description)
SELECT 'RETAILER', 'Retail shop owner'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE role_name = 'RETAILER'
);


-- Insert default admin user if it does not already exist
-- Default login credentials:
-- Email: admin@kangaromobiles.com
-- Password: admin (BCrypt hashed)
INSERT INTO users (
	first_name,
	last_name,
	business_name,
    email,
    mobile_number,
    password_hash,
    status,
    created_at
)
SELECT
	'admin',
	'admin',
	'Kangaroo Mobiles',
    'admin@kangaroomobiles.com',
    '9900990099',
    '$2a$10$D5Oy/Z03nn1bmrumjlIRY.4HM9HQzzp62sC4x/tvGsOSmpI36FW5G',
    'ACTIVE',
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@kangaromobiles.com'
);

-- Assign ADMIN role to the default admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.email = 'admin@kangaromobiles.com'
AND r.role_name = 'ADMIN'
ON CONFLICT (user_id, role_id) DO NOTHING;