-- Password for both users is 'password123' (BCrypt encoded)
INSERT INTO users (id, email, password_hash, created_at)
VALUES 
('123e4567-e89b-12d3-a456-426614174000', 'admin@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', CURRENT_TIMESTAMP),
('123e4567-e89b-12d3-a456-426614174001', 'user@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', CURRENT_TIMESTAMP);

INSERT INTO user_roles (user_id, role)
VALUES 
('123e4567-e89b-12d3-a456-426614174000', 'ROLE_ADMIN'),
('123e4567-e89b-12d3-a456-426614174000', 'ROLE_USER'),
('123e4567-e89b-12d3-a456-426614174001', 'ROLE_USER');