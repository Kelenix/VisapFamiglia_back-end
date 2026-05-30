-- =============================================================================
-- TEST DATA — VisApp Famiglia
-- Environnement de test local — UUIDs fixes pour idempotence totale
--
-- Comptes tests (mot de passe universel : Admin@2026)
-- ─── Admin ──────── admin@visapp.test / Admin@2026
-- ─── Agent ──────── agent01@visapp.test / Admin@2026 (secret code : Admin@2026)
-- ─── Garants ─────── garant01..04@visapp.test / Admin@2026
-- ─── Parents ─────── parent01..05@visapp.test / Admin@2026
-- ─── Étudiants ──── etudiant01..20@visapp.test / Admin@2026
-- =============================================================================

-- ──────────────────────────────────────────────────────────────────────────────
-- 1. AGENT
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO users (id, email, password_hash, first_name, last_name,
                   account_activated, email_verified, premium_active,
                   messaging_activated, preferred_locale, secret_code,
                   created_at, updated_at)
VALUES ('00000000-0000-0000-0003-000000000001',
        'agent01@visapp.test',
        '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
        'Camille', 'Becker',
        TRUE, TRUE, FALSE, TRUE, 'fr',
        '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
        now(), now())
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0003-000000000001', 'ROLE_AGENT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles
  WHERE user_id = '00000000-0000-0000-0003-000000000001' AND role_name = 'ROLE_AGENT');

-- ──────────────────────────────────────────────────────────────────────────────
-- 2. GARANTS (4 — tous activés)
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO users (id, email, password_hash, first_name, last_name,
                   account_activated, email_verified, premium_active,
                   messaging_activated, preferred_locale, created_at, updated_at)
VALUES
  ('00000000-0000-0000-0002-000000000001', 'garant01@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Martin', 'Dupont', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now()),
  ('00000000-0000-0000-0002-000000000002', 'garant02@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Fabrizio', 'Romano', TRUE, TRUE, FALSE, FALSE, 'it', now(), now()),
  ('00000000-0000-0000-0002-000000000003', 'garant03@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Sophie', 'Durand', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now()),
  ('00000000-0000-0000-0002-000000000004', 'garant04@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Jean-Pierre', 'Moreau', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now())
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0002-000000000001', 'ROLE_GARANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0002-000000000001' AND role_name = 'ROLE_GARANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0002-000000000002', 'ROLE_GARANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0002-000000000002' AND role_name = 'ROLE_GARANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0002-000000000003', 'ROLE_GARANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0002-000000000003' AND role_name = 'ROLE_GARANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0002-000000000004', 'ROLE_GARANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0002-000000000004' AND role_name = 'ROLE_GARANT');

-- ──────────────────────────────────────────────────────────────────────────────
-- 3. PARENTS (5)
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO users (id, email, password_hash, first_name, last_name,
                   account_activated, email_verified, premium_active,
                   messaging_activated, preferred_locale, created_at, updated_at)
VALUES
  ('00000000-0000-0000-0001-000000000001', 'parent01@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Valérie', 'Ngono', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now()),
  ('00000000-0000-0000-0001-000000000002', 'parent02@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Emmanuel', 'Nkolo', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now()),
  ('00000000-0000-0000-0001-000000000003', 'parent03@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Antoine', 'Fouda', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now()),
  ('00000000-0000-0000-0001-000000000004', 'parent04@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Cécile', 'Mballa', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now()),
  ('00000000-0000-0000-0001-000000000005', 'parent05@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Marie', 'Biya', TRUE, TRUE, FALSE, FALSE, 'fr', now(), now())
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0001-000000000001', 'ROLE_PARENT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0001-000000000001' AND role_name = 'ROLE_PARENT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0001-000000000002', 'ROLE_PARENT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0001-000000000002' AND role_name = 'ROLE_PARENT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0001-000000000003', 'ROLE_PARENT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0001-000000000003' AND role_name = 'ROLE_PARENT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0001-000000000004', 'ROLE_PARENT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0001-000000000004' AND role_name = 'ROLE_PARENT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0001-000000000005', 'ROLE_PARENT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0001-000000000005' AND role_name = 'ROLE_PARENT');

INSERT INTO parent_profiles (id, user_id, first_name, last_name, phone,
                              relationship_with_student, preferred_language, is_active)
VALUES
  ('00000000-0001-0001-0001-000000000001',
   '00000000-0000-0000-0001-000000000001',
   'Valérie', 'Ngono', '+237677001001', 'Mère', 'fr', TRUE),
  ('00000000-0001-0001-0001-000000000002',
   '00000000-0000-0000-0001-000000000002',
   'Emmanuel', 'Nkolo', '+237677002002', 'Père', 'fr', TRUE),
  ('00000000-0001-0001-0001-000000000003',
   '00000000-0000-0000-0001-000000000003',
   'Antoine', 'Fouda', '+237677003003', 'Oncle', 'fr', TRUE),
  ('00000000-0001-0001-0001-000000000004',
   '00000000-0000-0000-0001-000000000004',
   'Cécile', 'Mballa', '+237677004004', 'Tante', 'fr', TRUE),
  ('00000000-0001-0001-0001-000000000005',
   '00000000-0000-0000-0001-000000000005',
   'Marie', 'Biya', '+237677005005', 'Tutrice', 'fr', TRUE)
ON CONFLICT (user_id) DO NOTHING;

-- ──────────────────────────────────────────────────────────────────────────────
-- 4. ÉTUDIANTS (20)
--    s01–s12 : MAJEURS  (nés avant 2008, âge ≥ 18 en 2026)
--    s13–s20 : MINEURS  (nés après mai 2008, âge < 18 en 2026)
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO users (id, email, password_hash, first_name, last_name,
                   account_activated, email_verified, premium_active,
                   messaging_activated, preferred_locale, created_at, updated_at)
VALUES
  -- Majeurs ──────────────────────────────────────────────────────────────────
  ('00000000-0000-0000-0000-000000000001', 'etudiant01@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Alain', 'Kamga', TRUE, TRUE, FALSE, TRUE, 'fr',
   now() - interval '60 days', now() - interval '60 days'),
  ('00000000-0000-0000-0000-000000000002', 'etudiant02@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Béatrice', 'Essomba', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '55 days', now() - interval '55 days'),
  ('00000000-0000-0000-0000-000000000003', 'etudiant03@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Christian', 'Talla', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '50 days', now() - interval '50 days'),
  ('00000000-0000-0000-0000-000000000004', 'etudiant04@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Diane', 'Ngo Biyong', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '48 days', now() - interval '48 days'),
  ('00000000-0000-0000-0000-000000000005', 'etudiant05@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Eric', 'Mbida', TRUE, TRUE, TRUE, TRUE, 'fr',
   now() - interval '45 days', now() - interval '45 days'),
  ('00000000-0000-0000-0000-000000000006', 'etudiant06@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Fatou', 'Diallo', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '40 days', now() - interval '40 days'),
  ('00000000-0000-0000-0000-000000000007', 'etudiant07@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Georges', 'Atangana', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '38 days', now() - interval '38 days'),
  ('00000000-0000-0000-0000-000000000008', 'etudiant08@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Hélène', 'Nkomo', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '35 days', now() - interval '35 days'),
  ('00000000-0000-0000-0000-000000000009', 'etudiant09@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Ibrahima', 'Cissé', TRUE, TRUE, TRUE, TRUE, 'fr',
   now() - interval '50 days', now() - interval '50 days'),
  ('00000000-0000-0000-0000-000000000010', 'etudiant10@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Julie', 'Mvondo', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '45 days', now() - interval '45 days'),
  ('00000000-0000-0000-0000-000000000011', 'etudiant11@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Kevin', 'Zang', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '70 days', now() - interval '70 days'),
  ('00000000-0000-0000-0000-000000000012', 'etudiant12@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Laura', 'Belinga', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '65 days', now() - interval '65 days'),
  -- Mineurs ──────────────────────────────────────────────────────────────────
  ('00000000-0000-0000-0000-000000000013', 'etudiant13@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Marc', 'Owona', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '25 days', now() - interval '25 days'),
  ('00000000-0000-0000-0000-000000000014', 'etudiant14@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Nadia', 'Fouda', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '22 days', now() - interval '22 days'),
  ('00000000-0000-0000-0000-000000000015', 'etudiant15@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Oscar', 'Tsanga', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '20 days', now() - interval '20 days'),
  ('00000000-0000-0000-0000-000000000016', 'etudiant16@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Priscille', 'Abomo', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '18 days', now() - interval '18 days'),
  ('00000000-0000-0000-0000-000000000017', 'etudiant17@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Quentin', 'Ella', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '15 days', now() - interval '15 days'),
  ('00000000-0000-0000-0000-000000000018', 'etudiant18@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Rachel', 'Akono', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '12 days', now() - interval '12 days'),
  ('00000000-0000-0000-0000-000000000019', 'etudiant19@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Samuel', 'Onana', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '10 days', now() - interval '10 days'),
  ('00000000-0000-0000-0000-000000000020', 'etudiant20@visapp.test',
   '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
   'Tatiana', 'Mbock', TRUE, TRUE, FALSE, FALSE, 'fr',
   now() - interval '8 days', now() - interval '8 days')
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000001', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000001' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000002', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000002' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000003', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000003' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000004', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000004' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000005', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000005' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000006', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000006' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000007', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000007' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000008', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000008' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000009', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000009' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000010', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000010' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000011', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000011' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000012', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000012' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000013', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000013' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000014', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000014' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000015', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000015' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000016', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000016' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000017', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000017' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000018', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000018' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000019', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000019' AND role_name = 'ROLE_ETUDIANT');
INSERT INTO user_roles (user_id, role_name)
SELECT '00000000-0000-0000-0000-000000000020', 'ROLE_ETUDIANT'
WHERE NOT EXISTS (
  SELECT 1 FROM user_roles WHERE user_id = '00000000-0000-0000-0000-000000000020' AND role_name = 'ROLE_ETUDIANT');

-- ──────────────────────────────────────────────────────────────────────────────
-- 5. PROFILS ÉTUDIANTS
--    Majeurs : nés 1995–2005  |  Mineurs : nés 2009–2013
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO student_profiles (id, user_id, first_name, last_name, birth_date,
    birth_country, visa_deposit_country, language_level, current_study_level,
    phone, city, country_of_residence)
VALUES
  -- Majeurs
  ('00000000-0001-0000-0000-000000000001','00000000-0000-0000-0000-000000000001',
   'Alain','Kamga','2000-03-15','Cameroun','Cameroun','B2','LICENCE',
   '+237690001001','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000002','00000000-0000-0000-0000-000000000002',
   'Béatrice','Essomba','1999-07-22','Cameroun','Cameroun','B1','MASTER',
   '+237690001002','Douala','CM'),
  ('00000000-0001-0000-0000-000000000003','00000000-0000-0000-0000-000000000003',
   'Christian','Talla','2001-11-05','Cameroun','Cameroun','B2','BAC_PLUS_2',
   '+237690001003','Bafoussam','CM'),
  ('00000000-0001-0000-0000-000000000004','00000000-0000-0000-0000-000000000004',
   'Diane','Ngo Biyong','1998-04-18','Cameroun','Cameroun','B2','MASTER',
   '+237690001004','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000005','00000000-0000-0000-0000-000000000005',
   'Eric','Mbida','2003-09-30','Cameroun','Cameroun','B2','LICENCE',
   '+237690001005','Douala','CM'),
  ('00000000-0001-0000-0000-000000000006','00000000-0000-0000-0000-000000000006',
   'Fatou','Diallo','2002-01-12','Sénégal','Sénégal','A2','BAC',
   '+221776001006','Dakar','SN'),
  ('00000000-0001-0000-0000-000000000007','00000000-0000-0000-0000-000000000007',
   'Georges','Atangana','2000-06-25','Cameroun','Cameroun','B1','BAC_PLUS_1',
   '+237690001007','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000008','00000000-0000-0000-0000-000000000008',
   'Hélène','Nkomo','1997-12-03','Cameroun','Cameroun','B2','MASTER_2',
   '+237690001008','Douala','CM'),
  ('00000000-0001-0000-0000-000000000009','00000000-0000-0000-0000-000000000009',
   'Ibrahima','Cissé','2001-08-14','Guinée','Guinée','B2','LICENCE',
   '+224621001009','Conakry','GN'),
  ('00000000-0001-0000-0000-000000000010','00000000-0000-0000-0000-000000000010',
   'Julie','Mvondo','1996-03-20','Cameroun','Cameroun','B2','MASTER',
   '+237690001010','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000011','00000000-0000-0000-0000-000000000011',
   'Kevin','Zang','2004-10-08','Cameroun','Cameroun','B1','BAC',
   '+237690001011','Bafoussam','CM'),
  ('00000000-0001-0000-0000-000000000012','00000000-0000-0000-0000-000000000012',
   'Laura','Belinga','2003-05-17','Cameroun','Cameroun','B2','BAC_PLUS_1',
   '+237690001012','Douala','CM'),
  -- Mineurs
  ('00000000-0001-0000-0000-000000000013','00000000-0000-0000-0000-000000000013',
   'Marc','Owona','2009-02-28','Cameroun','Cameroun','A2','BAC',
   '+237690001013','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000014','00000000-0000-0000-0000-000000000014',
   'Nadia','Fouda','2010-07-11','Cameroun','Cameroun','A1','BAC',
   '+237690001014','Douala','CM'),
  ('00000000-0001-0000-0000-000000000015','00000000-0000-0000-0000-000000000015',
   'Oscar','Tsanga','2011-04-05','Cameroun','Cameroun','A2','BAC',
   '+237690001015','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000016','00000000-0000-0000-0000-000000000016',
   'Priscille','Abomo','2009-09-19','Cameroun','Cameroun','A2','BAC',
   '+237690001016','Bafoussam','CM'),
  ('00000000-0001-0000-0000-000000000017','00000000-0000-0000-0000-000000000017',
   'Quentin','Ella','2012-01-30','Gabon','Gabon','A1','BAC',
   '+24174001017','Libreville','GA'),
  ('00000000-0001-0000-0000-000000000018','00000000-0000-0000-0000-000000000018',
   'Rachel','Akono','2010-11-22','Cameroun','Cameroun','A2','BAC',
   '+237690001018','Yaoundé','CM'),
  ('00000000-0001-0000-0000-000000000019','00000000-0000-0000-0000-000000000019',
   'Samuel','Onana','2013-06-14','Cameroun','Cameroun','A1','BAC',
   '+237690001019','Douala','CM'),
  ('00000000-0001-0000-0000-000000000020','00000000-0000-0000-0000-000000000020',
   'Tatiana','Mbock','2011-08-03','Cameroun','Cameroun','A2','BAC',
   '+237690001020','Yaoundé','CM')
ON CONFLICT (user_id) DO NOTHING;

-- ──────────────────────────────────────────────────────────────────────────────
-- 6. ONBOARDING ÉTUDIANTS
--    ONBOARDING_COMPLETED   : s01, s05, s09 (B2 validé)
--    LANGUAGE_CERT_PENDING  : s02, s06, s08, s10 (B2 soumis)
--    ACCOUNT_CREATED        : tous les autres
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO student_onboarding (id, user_id, current_step,
    b2_certificate_provided, b2_certificate_validated,
    b2_certificate_type, b2_certificate_score, b2_certificate_filename,
    b2_certificate_submitted_at, b2_certificate_validated_at,
    validation_notes, created_at, updated_at)
VALUES
  ('00000000-0003-0000-0000-000000000001','00000000-0000-0000-0000-000000000001',
   'ONBOARDING_COMPLETED', TRUE, TRUE, 'DELF_B2', '74/100', 'delf_b2_kamga.pdf',
   now()-interval '30 days', now()-interval '15 days',
   'Diplôme authentique, niveau B2 confirmé.',
   now()-interval '60 days', now()-interval '15 days'),
  ('00000000-0003-0000-0000-000000000005','00000000-0000-0000-0000-000000000005',
   'ONBOARDING_COMPLETED', TRUE, TRUE, 'IELTS', '6.5', 'ielts_mbida.pdf',
   now()-interval '20 days', now()-interval '10 days',
   'Score IELTS équivalent B2.',
   now()-interval '45 days', now()-interval '10 days'),
  ('00000000-0003-0000-0000-000000000009','00000000-0000-0000-0000-000000000009',
   'ONBOARDING_COMPLETED', TRUE, TRUE, 'TCF', 'B2', 'tcf_cisse.pdf',
   now()-interval '25 days', now()-interval '12 days',
   'TCF niveau B2 validé.',
   now()-interval '50 days', now()-interval '12 days')
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO student_onboarding (id, user_id, current_step,
    b2_certificate_provided, b2_certificate_validated,
    b2_certificate_type, b2_certificate_score, b2_certificate_filename,
    b2_certificate_submitted_at, created_at, updated_at)
VALUES
  ('00000000-0003-0000-0000-000000000002','00000000-0000-0000-0000-000000000002',
   'LANGUAGE_CERTIFICATE_PENDING', TRUE, FALSE, 'DELF_B2', '68/100', 'delf_b2_essomba.pdf',
   now()-interval '5 days', now()-interval '30 days', now()-interval '5 days'),
  ('00000000-0003-0000-0000-000000000006','00000000-0000-0000-0000-000000000006',
   'LANGUAGE_CERTIFICATE_PENDING', TRUE, FALSE, 'TOEFL', '87', 'toefl_diallo.pdf',
   now()-interval '3 days', now()-interval '20 days', now()-interval '3 days'),
  ('00000000-0003-0000-0000-000000000008','00000000-0000-0000-0000-000000000008',
   'LANGUAGE_CERTIFICATE_PENDING', TRUE, FALSE, 'DALF_C1', 'C1', 'dalf_c1_nkomo.pdf',
   now()-interval '7 days', now()-interval '40 days', now()-interval '7 days'),
  ('00000000-0003-0000-0000-000000000010','00000000-0000-0000-0000-000000000010',
   'LANGUAGE_CERTIFICATE_PENDING', TRUE, FALSE, 'IELTS', '7.0', 'ielts_mvondo.pdf',
   now()-interval '2 days', now()-interval '35 days', now()-interval '2 days')
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO student_onboarding (id, user_id, current_step,
    b2_certificate_provided, b2_certificate_validated, created_at, updated_at)
VALUES
  ('00000000-0003-0000-0000-000000000003','00000000-0000-0000-0000-000000000003',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000004','00000000-0000-0000-0000-000000000004',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000007','00000000-0000-0000-0000-000000000007',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000011','00000000-0000-0000-0000-000000000011',
   'ACCOUNT_CREATED', FALSE, FALSE, now() - interval '70 days', now()),
  ('00000000-0003-0000-0000-000000000012','00000000-0000-0000-0000-000000000012',
   'ACCOUNT_CREATED', FALSE, FALSE, now() - interval '65 days', now()),
  ('00000000-0003-0000-0000-000000000013','00000000-0000-0000-0000-000000000013',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000014','00000000-0000-0000-0000-000000000014',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000015','00000000-0000-0000-0000-000000000015',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000016','00000000-0000-0000-0000-000000000016',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000017','00000000-0000-0000-0000-000000000017',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000018','00000000-0000-0000-0000-000000000018',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000019','00000000-0000-0000-0000-000000000019',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now()),
  ('00000000-0003-0000-0000-000000000020','00000000-0000-0000-0000-000000000020',
   'ACCOUNT_CREATED', FALSE, FALSE, now(), now())
ON CONFLICT (user_id) DO NOTHING;

-- ──────────────────────────────────────────────────────────────────────────────
-- 7. LIENS PARENT-ENFANT
--    parent01 → s01 (VERIFIED), s02 (VERIFIED)
--    parent02 → s03 (VERIFIED), s04 (PENDING)
--    parent03 → s05 (VERIFIED), s06 (VERIFIED), s07 (PENDING)
--    parent04 → s08 (VERIFIED), s09 (VERIFIED)
--    parent05 → s10 (PENDING)
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO parent_links (id, parent_id, child_id, status, verified_at)
VALUES
  ('00000000-0004-0000-0000-000000000001',
   '00000000-0000-0000-0001-000000000001',
   '00000000-0000-0000-0000-000000000001',
   'VERIFIED', now()-interval '20 days'),
  ('00000000-0004-0000-0000-000000000002',
   '00000000-0000-0000-0001-000000000001',
   '00000000-0000-0000-0000-000000000002',
   'VERIFIED', now()-interval '20 days'),
  ('00000000-0004-0000-0000-000000000003',
   '00000000-0000-0000-0001-000000000002',
   '00000000-0000-0000-0000-000000000003',
   'VERIFIED', now()-interval '15 days'),
  ('00000000-0004-0000-0000-000000000004',
   '00000000-0000-0000-0001-000000000002',
   '00000000-0000-0000-0000-000000000004',
   'PENDING', NULL),
  ('00000000-0004-0000-0000-000000000005',
   '00000000-0000-0000-0001-000000000003',
   '00000000-0000-0000-0000-000000000005',
   'VERIFIED', now()-interval '10 days'),
  ('00000000-0004-0000-0000-000000000006',
   '00000000-0000-0000-0001-000000000003',
   '00000000-0000-0000-0000-000000000006',
   'VERIFIED', now()-interval '10 days'),
  ('00000000-0004-0000-0000-000000000007',
   '00000000-0000-0000-0001-000000000003',
   '00000000-0000-0000-0000-000000000007',
   'PENDING', NULL),
  ('00000000-0004-0000-0000-000000000008',
   '00000000-0000-0000-0001-000000000004',
   '00000000-0000-0000-0000-000000000008',
   'VERIFIED', now()-interval '5 days'),
  ('00000000-0004-0000-0000-000000000009',
   '00000000-0000-0000-0001-000000000004',
   '00000000-0000-0000-0000-000000000009',
   'VERIFIED', now()-interval '5 days'),
  ('00000000-0004-0000-0000-000000000010',
   '00000000-0000-0000-0001-000000000005',
   '00000000-0000-0000-0000-000000000010',
   'PENDING', NULL)
ON CONFLICT (id) DO NOTHING;

-- ──────────────────────────────────────────────────────────────────────────────
-- 8. DOSSIERS DE VISA
--    DRAFT     : s01–s05  (VF-2026-001 à 005)
--    SUBMITTED : s06–s08  (VF-2026-006 à 008) — assignés à agent01
--    IN_REVIEW : s09, s10 (VF-2026-009, 010)  — assignés à agent01
--    APPROVED  : s11, s12 (VF-2026-011, 012)  — assignés à agent01
--    REJECTED  : s13      (VF-2026-013)        — assigné à agent01
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO visa_dossiers (id, user_id, dossier_number, status, visa_country,
    archived, created_at, updated_at)
VALUES
  ('00000000-0002-0000-0000-000000000001',
   '00000000-0000-0000-0000-000000000001',
   'VF-2026-001','DRAFT','Italie', FALSE,
   now()-interval '40 days', now()-interval '30 days'),
  ('00000000-0002-0000-0000-000000000002',
   '00000000-0000-0000-0000-000000000002',
   'VF-2026-002','DRAFT','Italie', FALSE,
   now()-interval '35 days', now()-interval '25 days'),
  ('00000000-0002-0000-0000-000000000003',
   '00000000-0000-0000-0000-000000000003',
   'VF-2026-003','DRAFT','Italie', FALSE,
   now()-interval '30 days', now()-interval '20 days'),
  ('00000000-0002-0000-0000-000000000004',
   '00000000-0000-0000-0000-000000000004',
   'VF-2026-004','DRAFT','Italie', FALSE,
   now()-interval '28 days', now()-interval '18 days'),
  ('00000000-0002-0000-0000-000000000005',
   '00000000-0000-0000-0000-000000000005',
   'VF-2026-005','DRAFT','France', FALSE,
   now()-interval '25 days', now()-interval '15 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO visa_dossiers (id, user_id, dossier_number, status, visa_country,
    archived, submitted_at, assigned_agent_id, created_at, updated_at)
VALUES
  ('00000000-0002-0000-0000-000000000006',
   '00000000-0000-0000-0000-000000000006',
   'VF-2026-006','SUBMITTED','Italie', FALSE,
   now()-interval '10 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '20 days', now()-interval '10 days'),
  ('00000000-0002-0000-0000-000000000007',
   '00000000-0000-0000-0000-000000000007',
   'VF-2026-007','SUBMITTED','Italie', FALSE,
   now()-interval '8 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '18 days', now()-interval '8 days'),
  ('00000000-0002-0000-0000-000000000008',
   '00000000-0000-0000-0000-000000000008',
   'VF-2026-008','SUBMITTED','Allemagne', FALSE,
   now()-interval '6 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '16 days', now()-interval '6 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO visa_dossiers (id, user_id, dossier_number, status, visa_country,
    archived, submitted_at, assigned_agent_id, created_at, updated_at)
VALUES
  ('00000000-0002-0000-0000-000000000009',
   '00000000-0000-0000-0000-000000000009',
   'VF-2026-009','IN_REVIEW','Italie', FALSE,
   now()-interval '12 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '22 days', now()-interval '5 days'),
  ('00000000-0002-0000-0000-000000000010',
   '00000000-0000-0000-0000-000000000010',
   'VF-2026-010','IN_REVIEW','Italie', FALSE,
   now()-interval '14 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '24 days', now()-interval '7 days'),
  ('00000000-0002-0000-0000-000000000011',
   '00000000-0000-0000-0000-000000000011',
   'VF-2026-011','APPROVED','Italie', FALSE,
   now()-interval '30 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '50 days', now()-interval '10 days'),
  ('00000000-0002-0000-0000-000000000012',
   '00000000-0000-0000-0000-000000000012',
   'VF-2026-012','APPROVED','Italie', FALSE,
   now()-interval '25 days',
   '00000000-0000-0000-0003-000000000001',
   now()-interval '45 days', now()-interval '8 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO visa_dossiers (id, user_id, dossier_number, status, visa_country,
    archived, submitted_at, assigned_agent_id, rejection_reason, created_at, updated_at)
VALUES
  ('00000000-0002-0000-0000-000000000013',
   '00000000-0000-0000-0000-000000000013',
   'VF-2026-013','REJECTED','Italie', FALSE,
   now()-interval '20 days',
   '00000000-0000-0000-0003-000000000001',
   'Documents incomplets : certificat de langue manquant.',
   now()-interval '40 days', now()-interval '5 days')
ON CONFLICT (id) DO NOTHING;

-- ──────────────────────────────────────────────────────────────────────────────
-- 9. ASSIGNATIONS DE GARANTS
--    garant01 → dossier s09 (IN_REVIEW)   ACCEPTED
--    garant02 → dossier s10 (IN_REVIEW)   ASSIGNED
--    garant03 → dossier s11 (APPROVED)    COMPLETED
--    garant04 → dossier s12 (APPROVED)    COMPLETED
-- ──────────────────────────────────────────────────────────────────────────────
INSERT INTO guarantor_assignments (id, dossier_id, guarantor_id, status, assigned_at)
VALUES
  ('00000000-0005-0000-0000-000000000001',
   '00000000-0002-0000-0000-000000000009',
   '00000000-0000-0000-0002-000000000001',
   'ACCEPTED', now()-interval '4 days'),
  ('00000000-0005-0000-0000-000000000002',
   '00000000-0002-0000-0000-000000000010',
   '00000000-0000-0000-0002-000000000002',
   'ASSIGNED', now()-interval '6 days'),
  ('00000000-0005-0000-0000-000000000003',
   '00000000-0002-0000-0000-000000000011',
   '00000000-0000-0000-0002-000000000003',
   'COMPLETED', now()-interval '9 days'),
  ('00000000-0005-0000-0000-000000000004',
   '00000000-0002-0000-0000-000000000012',
   '00000000-0000-0000-0002-000000000004',
   'COMPLETED', now()-interval '7 days')
ON CONFLICT (id) DO NOTHING;
