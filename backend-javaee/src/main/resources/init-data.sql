-- Initialize Roles
INSERT INTO roles (name, description, created_at, updated_at) 
VALUES ('ROLE_ADMIN', 'Administrator role with full access', NOW(), NOW())
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO roles (name, description, created_at, updated_at) 
VALUES ('ROLE_USER', 'Regular user role', NOW(), NOW())
ON DUPLICATE KEY UPDATE name=name;

-- Create default admin user
-- Password: Admin@123 (hashed with BCrypt)
INSERT INTO users (username, email, password, first_name, last_name, phone_number, is_active, created_at, updated_at)
VALUES ('admin', 'admin@hotel.com', '$2a$10$xqKhLz3jqVqKqKqKqKqKqOqKqKqKqKqKqKqKqKqKqKqKqKqKqKqKq', 'Admin', 'User', '+1234567890', true, NOW(), NOW())
ON DUPLICATE KEY UPDATE username=username;

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
ON DUPLICATE KEY UPDATE user_id=user_id;
