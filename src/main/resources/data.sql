-- Password for both users is 'password123' (BCrypt encoded)
INSERT INTO users (id, email, password_hash, created_at)
VALUES 
('123e4567-e89b-12d3-a456-426614174000', 'admin@example.com', '$2a$10$FgPH2kBfrIhFGyt85fGF3.SEOF0XXaYM6wJXbENoGRLIt4W7BuDFG', CURRENT_TIMESTAMP),
('123e4567-e89b-12d3-a456-426614174001', 'user@example.com', '$2a$10$FgPH2kBfrIhFGyt85fGF3.SEOF0XXaYM6wJXbENoGRLIt4W7BuDFG', CURRENT_TIMESTAMP);

INSERT INTO user_roles (user_id, role)
VALUES 
('123e4567-e89b-12d3-a456-426614174000', 'ROLE_ADMIN'),
('123e4567-e89b-12d3-a456-426614174000', 'ROLE_USER'),
('123e4567-e89b-12d3-a456-426614174001', 'ROLE_USER');