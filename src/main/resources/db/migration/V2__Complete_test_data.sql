-- V2__Complete_test_data.sql
-- Données de test complètes pour VisApp Famiglia

-- =====================================================
-- UTILISATEURS DE TEST
-- =====================================================
INSERT INTO users (id, email, password_hash, preferred_locale, premium_active, email_verified, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440001'), 'admin@visapp.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', true,  true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440002'), 'agent@visapp.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', true,  true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440003'), 'child1@test.com',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440004'), 'parent1@test.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440005'), 'garant1@test.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440007'), 'child2@test.com',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440008'), 'parent2@test.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440009'), 'garant2@test.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW());

-- =====================================================
-- RÔLES
-- =====================================================
INSERT INTO user_roles (user_id, role_name) VALUES
(UNHEX('550e8400e29b41d4a716446655440001'), 'ROLE_ADMIN'),
(UNHEX('550e8400e29b41d4a716446655440002'), 'ROLE_AGENT'),
(UNHEX('550e8400e29b41d4a716446655440003'), 'ROLE_ETUDIANT'),
(UNHEX('550e8400e29b41d4a716446655440004'), 'ROLE_PARENT'),
(UNHEX('550e8400e29b41d4a716446655440005'), 'ROLE_GARANT'),
(UNHEX('550e8400e29b41d4a716446655440007'), 'ROLE_ETUDIANT'),
(UNHEX('550e8400e29b41d4a716446655440008'), 'ROLE_PARENT'),
(UNHEX('550e8400e29b41d4a716446655440009'), 'ROLE_GARANT');

-- =====================================================
-- PROFILS ÉTUDIANTS
-- =====================================================
INSERT INTO student_profiles (id, user_id, first_name, last_name, birth_date, birth_country, visa_deposit_country, language_level, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440011'), UNHEX('550e8400e29b41d4a716446655440003'), 'Jean',  'Dupont', '2000-05-15', 'Cameroun', 'Italie',   'B2', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440012'), UNHEX('550e8400e29b41d4a716446655440007'), 'Alice', 'Martin', '2001-07-12', 'Cameroun', 'France',   'C1', NOW(), NOW());

-- =====================================================
-- DOSSIERS VISA
-- =====================================================
INSERT INTO visa_dossiers (id, user_id, dossier_number, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440015'), UNHEX('550e8400e29b41d4a716446655440003'), 'DOS-2024-001', 'DRAFT',     NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440016'), UNHEX('550e8400e29b41d4a716446655440004'), 'DOS-2024-002', 'SUBMITTED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440017'), UNHEX('550e8400e29b41d4a716446655440007'), 'DOS-2024-003', 'PENDING',   NOW(), NOW());

-- =====================================================
-- LIENS PARENT-ENFANT
-- =====================================================
INSERT INTO parent_links (id, parent_id, child_id, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440035'), UNHEX('550e8400e29b41d4a716446655440004'), UNHEX('550e8400e29b41d4a716446655440003'), 'VERIFIED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440036'), UNHEX('550e8400e29b41d4a716446655440008'), UNHEX('550e8400e29b41d4a716446655440007'), 'VERIFIED', NOW(), NOW());

-- =====================================================
-- ASSIGNATIONS GARANTS
-- =====================================================
INSERT INTO guarantor_assignments (id, dossier_id, guarantor_id, status, assigned_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440037'), UNHEX('550e8400e29b41d4a716446655440015'), UNHEX('550e8400e29b41d4a716446655440005'), 'ASSIGNED', NOW()),
(UNHEX('550e8400e29b41d4a716446655440038'), UNHEX('550e8400e29b41d4a716446655440017'), UNHEX('550e8400e29b41d4a716446655440009'), 'ASSIGNED', NOW());

