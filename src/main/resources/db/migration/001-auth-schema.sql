-- =====================================================
-- USERS TABLE
-- Stores authentication credentials for system users
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,                       -- Auto-generated user ID
    first_name VARCHAR(255) NOT NULL,				-- First name of the user
    last_name VARCHAR(255) NOT NULL,				-- Last name of the user
    business_name VARCHAR(255),                     -- usiness or shop name
    email VARCHAR(255) UNIQUE NOT NULL,             -- Unique email used for login
    mobile_number VARCHAR(20) UNIQUE NOT NULL,      -- Unique mobile number
    password_hash VARCHAR(255) NOT NULL,            -- BCrypt hashed password
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- User status (ACTIVE / DISABLED / BLOCKED)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- Record creation time
    updated_at TIMESTAMP                            -- Record update time
);

-- Index to speed up email lookups during login
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Index to speed up lookups by mobile number
CREATE INDEX IF NOT EXISTS idx_users_mobile ON users(mobile_number);

-- =====================================================
-- ROLES TABLE
-- Stores system roles for authorization
-- Example: ADMIN, RETAILER, SUPPLIER
-- =====================================================
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,            -- Auto-generated role ID
    role_name VARCHAR(50) UNIQUE NOT NULL, -- Unique role name
    description VARCHAR(255)             -- Optional role description
);



-- =====================================================
-- USER_ROLES TABLE
-- Maps users to roles (Many-to-Many relationship)
-- A user can have multiple roles
-- =====================================================
CREATE TABLE IF NOT EXISTS user_roles (
    id BIGSERIAL PRIMARY KEY,              -- Mapping record ID
    user_id BIGINT NOT NULL,               -- Reference to users.id
    role_id BIGINT NOT NULL,               -- Reference to roles.id
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign key to users table
    CONSTRAINT fk_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    -- Foreign key to roles table
    CONSTRAINT fk_role
        FOREIGN KEY (role_id) REFERENCES roles(id),

    -- Prevent duplicate role assignment for the same user
    CONSTRAINT unique_user_role
        UNIQUE (user_id, role_id)
);



-- =====================================================
-- REFRESH_TOKENS TABLE
-- Stores JWT refresh tokens for session renewal
-- =====================================================
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGSERIAL PRIMARY KEY,                -- Refresh token record ID
    user_id BIGINT NOT NULL,                 -- Reference to users.id
    token VARCHAR(500) NOT NULL,             -- Refresh token value
    expiry_date TIMESTAMP NOT NULL,          -- Expiration timestamp
    revoked BOOLEAN DEFAULT FALSE,           -- Indicates if token is revoked
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign key linking refresh token to user
    CONSTRAINT fk_refresh_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);



-- =====================================================
-- LOGIN_AUDIT TABLE
-- Tracks login attempts and session activity
-- Useful for security monitoring
-- =====================================================
CREATE TABLE IF NOT EXISTS login_audit (
    id BIGSERIAL PRIMARY KEY,          -- Login audit record ID
    user_id BIGINT,                    -- Reference to users.id
    login_time TIMESTAMP,              -- Timestamp of login attempt
    ip_address VARCHAR(50),            -- Client IP address
    device VARCHAR(255),               -- Device or browser info
    status VARCHAR(20)                 -- Login result (SUCCESS / FAILED)
);