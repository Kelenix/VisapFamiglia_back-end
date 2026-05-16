-- V10__Insert_All_Reference_Data.sql
-- Insertion sécurisée (PostgreSQL) — ON CONFLICT DO NOTHING
-- Exécuté une seule fois par Flyway au démarrage.

-- =====================================================================
-- PAYS
-- =====================================================================
INSERT INTO countries (code, name, region, active, display_order) VALUES
('CM', 'Cameroun',       'Afrique',           TRUE, 1),
('IT', 'Italie',         'Europe',            TRUE, 2),
('FR', 'France',         'Europe',            TRUE, 3),
('US', 'États-Unis',     'Amérique du Nord',  TRUE, 4),
('CA', 'Canada',         'Amérique du Nord',  TRUE, 5),
('GB', 'Royaume-Uni',    'Europe',            TRUE, 6),
('DE', 'Allemagne',      'Europe',            TRUE, 7),
('ES', 'Espagne',        'Europe',            TRUE, 8),
('BE', 'Belgique',       'Europe',            TRUE, 9),
('CH', 'Suisse',         'Europe',            TRUE, 10),
('SN', 'Sénégal',        'Afrique',           TRUE, 11),
('CI', 'Côte d''Ivoire', 'Afrique',           TRUE, 12),
('MA', 'Maroc',          'Afrique',           TRUE, 13),
('TN', 'Tunisie',        'Afrique',           TRUE, 14),
('DZ', 'Algérie',        'Afrique',           TRUE, 15),
('NG', 'Nigéria',        'Afrique',           TRUE, 16),
('GH', 'Ghana',          'Afrique',           TRUE, 17),
('KE', 'Kenya',          'Afrique',           TRUE, 18),
('ZA', 'Afrique du Sud', 'Afrique',           TRUE, 19),
('EG', 'Égypte',         'Afrique',           TRUE, 20),
('PT', 'Portugal',       'Europe',            TRUE, 21),
('NL', 'Pays-Bas',       'Europe',            TRUE, 22),
('AT', 'Autriche',       'Europe',            TRUE, 23),
('BR', 'Brésil',         'Amérique du Sud',   TRUE, 24),
('CN', 'Chine',          'Asie',              TRUE, 25)
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- CERTIFICATS DE LANGUE
-- =====================================================================
INSERT INTO language_certificate_types (code, name, language, description, available_levels, active, display_order) VALUES
('DELF_A1',      'DELF A1',       'Français', 'Diplôme d''Études en Langue Française A1',       'A1',                TRUE, 1),
('DELF_A2',      'DELF A2',       'Français', 'Diplôme d''Études en Langue Française A2',       'A2',                TRUE, 2),
('DELF_B1',      'DELF B1',       'Français', 'Diplôme d''Études en Langue Française B1',       'B1',                TRUE, 3),
('DELF_B2',      'DELF B2',       'Français', 'Diplôme d''Études en Langue Française B2',       'B2',                TRUE, 4),
('DALF_C1',      'DALF C1',       'Français', 'Diplôme Approfondi de Langue Française C1',      'C1',                TRUE, 5),
('DALF_C2',      'DALF C2',       'Français', 'Diplôme Approfondi de Langue Française C2',      'C2',                TRUE, 6),
('TCF',          'TCF',           'Français', 'Test de Connaissance du Français',                'A1,A2,B1,B2,C1,C2', TRUE, 7),
('TEF',          'TEF',           'Français', 'Test d''Évaluation de Français',                  'A1,A2,B1,B2,C1,C2', TRUE, 8),
('TOEFL',        'TOEFL',         'Anglais',  'Test of English as a Foreign Language',           'Beginner,Intermediate,Advanced', TRUE, 9),
('IELTS',        'IELTS',         'Anglais',  'International English Language Testing System',   'A1,A2,B1,B2,C1,C2', TRUE, 10),
('TOEIC',        'TOEIC',         'Anglais',  'Test of English for International Communication', 'Beginner,Intermediate,Advanced', TRUE, 11),
('CAMBRIDGE_FCE','Cambridge FCE', 'Anglais',  'First Certificate in English',                   'B2',                TRUE, 12),
('CAMBRIDGE_CAE','Cambridge CAE', 'Anglais',  'Certificate in Advanced English',                'C1',                TRUE, 13),
('CAMBRIDGE_CPE','Cambridge CPE', 'Anglais',  'Certificate of Proficiency in English',          'C2',                TRUE, 14),
('CELI_B1',      'CELI B1',       'Italien',  'Certificazione di Conoscenza della Lingua Italiana B1', 'B1', TRUE, 17),
('CELI_B2',      'CELI B2',       'Italien',  'Certificazione di Conoscenza della Lingua Italiana B2', 'B2', TRUE, 18),
('CELI_C1',      'CELI C1',       'Italien',  'Certificazione di Conoscenza della Lingua Italiana C1', 'C1', TRUE, 19),
('CILS_B1',      'CILS B1',       'Italien',  'Certificazione di Italiano come Lingua Straniera B1',  'B1', TRUE, 23),
('CILS_B2',      'CILS B2',       'Italien',  'Certificazione di Italiano come Lingua Straniera B2',  'B2', TRUE, 24),
('CILS_C1',      'CILS C1',       'Italien',  'Certificazione di Italiano come Lingua Straniera C1',  'C1', TRUE, 25),
('PLIDA_B2',     'PLIDA B2',      'Italien',  'Progetto Lingua Italiana Dante Alighieri B2',           'B2', TRUE, 30)
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- NIVEAUX D'ÉDUCATION
-- =====================================================================
INSERT INTO education_levels (code, name, description, level_order, active, display_order) VALUES
('BAC',        'Baccalauréat', 'Diplôme de fin d''études secondaires',              1, TRUE, 1),
('BAC_PLUS_1', 'Bac +1',       'Première année d''études supérieures',               2, TRUE, 2),
('BAC_PLUS_2', 'Bac +2',       'Deuxième année d''études supérieures',               3, TRUE, 3),
('LICENCE',    'Licence',      'Diplôme de premier cycle universitaire (3 ans)',     4, TRUE, 4),
('MAITRISE',   'Maîtrise',     'Diplôme de deuxième cycle universitaire (4 ans)',    5, TRUE, 5),
('MASTER',     'Master',       'Diplôme de deuxième cycle universitaire (5 ans)',    6, TRUE, 6),
('MASTER_2',   'Master 2',     'Diplôme de deuxième cycle universitaire approfondi', 7, TRUE, 7),
('DOCTORAT',   'Doctorat',     'Diplôme de troisième cycle universitaire',           8, TRUE, 8),
('BTS',        'BTS',          'Brevet de Technicien Supérieur',                     3, TRUE, 9),
('DUT',        'DUT',          'Diplôme Universitaire de Technologie',               3, TRUE, 10),
('CAP',        'CAP',          'Certificat d''Aptitude Professionnelle',             1, TRUE, 12)
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- TYPES DE RELATIONS
-- =====================================================================
INSERT INTO relationship_types (code, name, description, category, active, display_order) VALUES
('PARENT',           'Parent',            'Père ou mère de l''étudiant',                             'FAMILLE', TRUE, 1),
('TUTEUR',           'Tuteur légal',      'Tuteur légal de l''étudiant',                             'FAMILLE', TRUE, 2),
('ONCLE',            'Oncle/Tante',       'Oncle ou tante de l''étudiant',                           'FAMILLE', TRUE, 3),
('COUSIN',           'Cousin/Cousine',    'Cousin ou cousine de l''étudiant',                        'FAMILLE', TRUE, 4),
('GRAND_PARENT',     'Grand-parent',      'Grand-père ou grand-mère de l''étudiant',                 'FAMILLE', TRUE, 5),
('FRERE',            'Frère/Sœur',        'Frère ou sœur de l''étudiant',                           'FAMILLE', TRUE, 6),
('GARANT_FINANCIER', 'Garant financier',  'Personne s''engageant financièrement pour l''étudiant',  'GARANT',  TRUE, 7),
('GARANT_MORAL',     'Garant moral',      'Personne s''engageant moralement pour l''étudiant',      'GARANT',  TRUE, 8),
('SPONSOR',          'Sponsor',           'Personne ou organisation sponsorisant l''étudiant',      'GARANT',  TRUE, 9),
('AMI',              'Ami de la famille', 'Ami proche de la famille',                               'AUTRE',   TRUE, 10),
('CONSEILLER',       'Conseiller',        'Conseiller académique ou professionnel',                  'AUTRE',   TRUE, 11),
('AUTRE',            'Autre',             'Autre type de relation',                                  'AUTRE',   TRUE, 12)
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- TYPES D'INSTITUTIONS
-- =====================================================================
INSERT INTO institution_types (code, name, description, active, display_order) VALUES
('UNIVERSITE',         'Université',              'Établissement d''enseignement supérieur public ou privé',  TRUE, 1),
('ECOLE_LANGUE',       'École de langue',         'Établissement spécialisé dans l''enseignement des langues', TRUE, 2),
('AGENCE_VOYAGE',      'Agence de voyage',        'Agence spécialisée dans l''organisation de voyages',        TRUE, 3),
('ASSURANCE',          'Compagnie d''assurance',  'Compagnie d''assurance pour étudiants',                     TRUE, 4),
('BANQUE',             'Banque',                  'Établissement bancaire proposant des services financiers',  TRUE, 5),
('CONSULAT',           'Consulat/Ambassade',       'Représentation diplomatique d''un pays',                    TRUE, 6),
('ORGANISME_FORMATION','Organisme de formation',  'Organisme proposant des formations professionnelles',       TRUE, 7),
('ASSOCIATION',        'Association',             'Association à but non lucratif',                            TRUE, 8),
('FONDATION',          'Fondation',               'Fondation à but caritatif ou éducatif',                    TRUE, 9),
('AUTRE',              'Autre',                   'Autre type d''institution',                                 TRUE, 10)
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- TYPES DE DÉPARTEMENTS
-- =====================================================================
INSERT INTO department_types (code, name, description, active, display_order) VALUES
('VALIDATION',  'Validation des documents', 'Service chargé de la validation des documents', TRUE, 1),
('SUPPORT',     'Support client',           'Service d''assistance et de support',            TRUE, 2),
('ADMIN',       'Administration',           'Service administratif et de gestion',            TRUE, 3),
('FINANCE',     'Finance',                  'Service financier et comptable',                 TRUE, 4),
('RH',          'Ressources Humaines',      'Service des ressources humaines',                TRUE, 5),
('TECHNIQUE',   'Technique',               'Service technique et informatique',              TRUE, 6),
('COMMERCIAL',  'Commercial',              'Service commercial et marketing',                TRUE, 7),
('JURIDIQUE',   'Juridique',               'Service juridique et légal',                     TRUE, 8),
('PARTENARIAT', 'Partenariat',             'Service de gestion des partenaires',             TRUE, 9),
('QUALITE',     'Qualité',                 'Service de contrôle qualité',                    TRUE, 10)
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- COMPTE ADMINISTRATEUR PAR DÉFAUT
-- Email    : admin@visapp.test
-- Mot de passe : Admin@2026 (haché BCrypt)
-- =====================================================================
INSERT INTO users (
    email, password_hash, first_name, last_name,
    account_activated, email_verified, premium_active,
    messaging_activated, preferred_locale, created_at, updated_at
) VALUES (
    'admin@visapp.test',
    '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
    'Super', 'Admin',
    TRUE, TRUE, FALSE, FALSE, 'fr', NOW(), NOW()
)
ON CONFLICT (email) DO NOTHING;

-- Assigner le rôle ROLE_ADMIN
INSERT INTO user_roles (user_id, role_name)
SELECT id, 'ROLE_ADMIN'
FROM users
WHERE email = 'admin@visapp.test'
  AND NOT EXISTS (
    SELECT 1 FROM user_roles ur2
    WHERE ur2.user_id = users.id AND ur2.role_name = 'ROLE_ADMIN'
  );
