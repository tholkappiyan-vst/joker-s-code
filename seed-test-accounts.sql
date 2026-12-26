-- =============================================================
-- Seed test accounts for Sodak Platform
-- Password for all accounts: Test@1234
-- Run this once against your Supabase database
-- =============================================================

BEGIN;

-- 1. Seed roles (skip if already exist)
INSERT INTO roles (role_name)
VALUES ('CANDIDATE'), ('AUTHOR'), ('ADMIN'), ('SUPERADMIN')
ON CONFLICT ON CONSTRAINT uk_role_name DO NOTHING;

-- 2. Create users
INSERT INTO users (email, password_hash, account_status)
VALUES
  ('superadmin@sodak.com', '$2b$10$H8NrDa6KCFdXpcztBVTbE.s9WkzmIpZ3eR.scSHHd70coro3kouaK', 'ACTIVE'),
  ('admin@sodak.com',      '$2b$10$H8NrDa6KCFdXpcztBVTbE.s9WkzmIpZ3eR.scSHHd70coro3kouaK', 'ACTIVE'),
  ('author@sodak.com',     '$2b$10$H8NrDa6KCFdXpcztBVTbE.s9WkzmIpZ3eR.scSHHd70coro3kouaK', 'ACTIVE'),
  ('candidate@sodak.com',  '$2b$10$H8NrDa6KCFdXpcztBVTbE.s9WkzmIpZ3eR.scSHHd70coro3kouaK', 'ACTIVE')
ON CONFLICT (email) DO NOTHING;

-- 3. Assign roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u, roles r
WHERE (u.email = 'superadmin@sodak.com' AND r.role_name IN ('SUPERADMIN', 'ADMIN'))
   OR (u.email = 'admin@sodak.com'      AND r.role_name = 'ADMIN')
   OR (u.email = 'author@sodak.com'     AND r.role_name = 'AUTHOR')
   OR (u.email = 'candidate@sodak.com'  AND r.role_name = 'CANDIDATE')
ON CONFLICT DO NOTHING;

-- 4. Create candidate profiles
INSERT INTO candidate_profiles (user_id, first_name, last_name, bio)
SELECT u.user_id, v.first_name, v.last_name, v.bio
FROM users u
JOIN (VALUES
  ('superadmin@sodak.com', 'Super',    'Admin',     'Super admin account'),
  ('admin@sodak.com',      'Platform', 'Admin',     'Admin account'),
  ('candidate@sodak.com',  'Test',     'Candidate', 'Test candidate account')
) AS v(email, first_name, last_name, bio) ON u.email = v.email
ON CONFLICT (user_id) DO NOTHING;

-- 5. Create author profile
INSERT INTO author_profiles (user_id, first_name, last_name, bio)
SELECT u.user_id, 'Test', 'Author', 'Test author account'
FROM users u
WHERE u.email = 'author@sodak.com'
ON CONFLICT (user_id) DO NOTHING;

COMMIT;

-- Verify
SELECT u.user_id, u.email, u.account_status, string_agg(r.role_name, ', ') AS roles
FROM users u
JOIN user_roles ur ON ur.user_id = u.user_id
JOIN roles r ON r.role_id = ur.role_id
WHERE u.email IN ('superadmin@sodak.com', 'admin@sodak.com', 'author@sodak.com', 'candidate@sodak.com')
GROUP BY u.user_id, u.email, u.account_status
ORDER BY u.user_id;
