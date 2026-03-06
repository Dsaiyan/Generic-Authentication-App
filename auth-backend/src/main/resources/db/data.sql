INSERT INTO roles (id, name, created_at, updated_at, is_deleted) VALUES
(gen_random_uuid(), 'ROLE_ADMIN', NOW(), NOW(), false),
(gen_random_uuid(), 'ROLE_USER', NOW(), NOW(), false),
(gen_random_uuid(), 'ROLE_MODERATOR', NOW(), NOW(), false),
(gen_random_uuid(), 'ROLE_MANAGER', NOW(), NOW(), false),
(gen_random_uuid(), 'ROLE_GUEST', NOW(), NOW(), false)
ON CONFLICT (name) DO NOTHING;