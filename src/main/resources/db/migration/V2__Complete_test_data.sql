-- V2__Complete_test_data.sql
-- Données de test complètes pour VisApp Famiglia

-- =====================================================
-- DONNÉES DE BASE COMPLÈTES
-- =====================================================

-- Utilisateurs de test avec des UUIDs fixes pour la reproductibilité
INSERT INTO users (id, email, password_hash, preferred_locale, premium_active, email_verified, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440001'), 'admin@visapp.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', true, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440002'), 'agent@visapp.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', true, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440003'), 'etudiant@test.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440004'), 'parent@test.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440005'), 'garant@test.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'fr', false, true, NOW(), NOW());

-- Attribution des rôles aux utilisateurs
INSERT INTO user_roles (user_id, role_name) VALUES
(UNHEX('550e8400e29b41d4a716446655440001'), 'ROLE_ADMIN'),
(UNHEX('550e8400e29b41d4a716446655440002'), 'ROLE_AGENT'),
(UNHEX('550e8400e29b41d4a716446655440003'), 'ROLE_ETUDIANT'),
(UNHEX('550e8400e29b41d4a716446655440004'), 'ROLE_PARENT'),
(UNHEX('550e8400e29b41d4a716446655440005'), 'ROLE_GARANT');


-- 2 profils étudiants de test
INSERT INTO student_profiles (id, user_id, first_name, last_name, birth_date, birth_country, visa_deposit_country, language_level, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440011'), UNHEX('550e8400e29b41d4a716446655440003'), 'Jean', 'Dupont', '2000-05-15', 'Cameroun', 'Italie', 'B2', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440012'), UNHEX('550e8400e29b41d4a716446655440004'), 'Marie', 'Dupont', '1975-03-20', 'Cameroun', 'Cameroun', 'C1', NOW(), NOW());

-- 2 dossiers de visa de test
INSERT INTO visa_dossiers (id, user_id, dossier_number, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440015'), UNHEX('550e8400e29b41d4a716446655440003'), 'DOS-2024-001', 'DRAFT', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440016'), UNHEX('550e8400e29b41d4a716446655440004'), 'DOS-2024-002', 'SUBMITTED', NOW(), NOW());

-- 2 documents de test
INSERT INTO documents (id, filename, original_filename, content_type, file_size, file_hash, document_type, status, uploaded_by, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440019'), 'passport_jean.pdf', 'passport.pdf', 'application/pdf', 1024000, 'abc123hash456', 'PASSPORT', 'PENDING', UNHEX('550e8400e29b41d4a716446655440003'), NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440020'), 'diploma_jean.pdf', 'diploma.pdf', 'application/pdf', 2048000, 'def789hash012', 'DIPLOMA', 'VERIFIED', UNHEX('550e8400e29b41d4a716446655440003'), NOW(), NOW());

-- 2 assignations de documents
INSERT INTO document_assignments (id, document_id, dossier_id, assignment_type, created_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440027'), UNHEX('550e8400e29b41d4a716446655440019'), UNHEX('550e8400e29b41d4a716446655440015'), 'REQUIRED', NOW()),
(UNHEX('550e8400e29b41d4a716446655440028'), UNHEX('550e8400e29b41d4a716446655440020'), UNHEX('550e8400e29b41d4a716446655440015'), 'SUPPORTING', NOW());

-- Liens parent-enfant (enrichis)
INSERT INTO parent_links (id, parent_id, child_id, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440035'), UNHEX('550e8400e29b41d4a716446655440004'), UNHEX('550e8400e29b41d4a716446655440003'), 'VERIFIED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440036'), UNHEX('550e8400e29b41d4a716446655440008'), UNHEX('550e8400e29b41d4a716446655440007'), 'VERIFIED', NOW(), NOW());

-- Assignations de garants (enrichies)
INSERT INTO guarantor_assignments (id, dossier_id, guarantor_id, status, assigned_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440037'), UNHEX('550e8400e29b41d4a716446655440015'), UNHEX('550e8400e29b41d4a716446655440005'), 'ASSIGNED', NOW()),
(UNHEX('550e8400e29b41d4a716446655440038'), UNHEX('550e8400e29b41d4a716446655440017'), UNHEX('550e8400e29b41d4a716446655440009'), 'ASSIGNED', NOW());

-- Notifications de test (enrichies avec plus de types)
INSERT INTO notifications (id, recipient_id, title, message, type, channel, status, priority, category, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440039'), UNHEX('550e8400e29b41d4a716446655440003'), 'Bienvenue sur VisApp', 'Votre compte a été créé avec succès !', 'INFO', 'EMAIL', 'READ', 'LOW', 'ACCOUNT', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440040'), UNHEX('550e8400e29b41d4a716446655440003'), 'Document vérifié', 'Votre diplôme a été vérifié et approuvé.', 'SUCCESS', 'EMAIL', 'UNREAD', 'MEDIUM', 'DOCUMENT', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440041'), UNHEX('550e8400e29b41d4a716446655440003'), 'Nouveau document requis', 'Veuillez télécharger votre CV pour compléter votre dossier.', 'WARNING', 'EMAIL', 'UNREAD', 'HIGH', 'DOCUMENT', NOW(), NOW()),

-- Posts du forum de test (enrichis)
INSERT INTO forum_posts (id, title, content, author_id, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440045'), 'Bienvenue sur le forum VisApp', 'Bienvenue à tous les étudiants ! N''hésitez pas à poser vos questions sur les visas, les études à l''étranger, ou tout autre sujet.', UNHEX('550e8400e29b41d4a716446655440003'), 'PUBLISHED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440046'), 'Conseils pour les dossiers de visa', 'Voici quelques conseils pour préparer votre dossier de visa : commencez tôt, vérifiez tous les documents, et n''hésitez pas à demander de l''aide !', UNHEX('550e8400e29b41d4a716446655440002'), 'PUBLISHED', NOW(), NOW());

-- Commentaires du forum de test (enrichis)
INSERT INTO forum_comments (id, content, author_id, post_id, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440049'), 'Merci pour ces conseils très utiles !', UNHEX('550e8400e29b41d4a716446655440003'), UNHEX('550e8400e29b41d4a716446655440046'), 'PUBLISHED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440050'), 'Je recommande aussi de commencer tôt !', UNHEX('550e8400e29b41d4a716446655440004'), UNHEX('550e8400e29b41d4a716446655440046'), 'PUBLISHED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440051'), 'Quelle université recommandes-tu en Italie ?', UNHEX('550e8400e29b41d4a716446655440003'), UNHEX('550e8400e29b41d4a716446655440047'), 'PUBLISHED', NOW(), NOW()),

-- Certificats de langue de test (enrichis)
INSERT INTO language_certificates (id, student_profile_id, certificate_type, level, score, issue_date, expiry_date, issuing_organization, certificate_number, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440055'), UNHEX('550e8400e29b41d4a716446655440011'), 'TOEFL', 'B2', '85/120', '2024-01-15', '2026-01-15', 'ETS', 'TOEFL-2024-001', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440056'), UNHEX('550e8400e29b41d4a716446655440011'), 'DELF', 'B2', '75/100', '2023-06-20', '2028-06-20', 'CIEP', 'DELF-2023-001', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440057'), UNHEX('550e8400e29b41d4a716446655440013'), 'IELTS', 'B1', '6.5/9.0', '2024-02-10', '2026-02-10', 'British Council', 'IELTS-2024-001', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440058'), UNHEX('550e8400e29b41d4a716446655440013'), 'TestDaF', 'B2', '4/5', '2023-12-05', '2028-12-05', 'TestDaF-Institut', 'TestDaF-2023-001', NOW(), NOW());

-- Demandes d'admission de test (enrichies)
INSERT INTO admission_requests (id, student_profile_id, university_name, course_name, academic_year, status, created_at, updated_at) VALUES
(UNHEX('550e8400e29b41d4a716446655440059'), UNHEX('550e8400e29b41d4a716446655440011'), 'Università di Milano', 'Ingegneria Informatica', '2024-2025', 'PENDING', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440060'), UNHEX('550e8400e29b41d4a716446655440011'), 'Politecnico di Torino', 'Computer Science', '2024-2025', 'ACCEPTED', NOW(), NOW()),
(UNHEX('550e8400e29b41d4a716446655440061'), UNHEX('550e8400e29b41d4a716446655440013'), 'Technische Universität München', 'Informatik', '2024-2025', 'UNDER_REVIEW', NOW(), NOW()),
--
-- =====================================================
-- FIN DES DONNÉES DE TEST COMPLÈTES
-- =====================================================
