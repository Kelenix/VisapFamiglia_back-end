-- Migration pour les données de référence
-- Création des tables et insertion des données de base

-- Table des pays
CREATE TABLE IF NOT EXISTS countries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(2) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    region VARCHAR(50),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des types de certificats de langue
CREATE TABLE IF NOT EXISTS language_certificate_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    language VARCHAR(50) NOT NULL,
    description TEXT,
    available_levels VARCHAR(200),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des niveaux d'éducation
CREATE TABLE IF NOT EXISTS education_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    level_order INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des types de relations
CREATE TABLE IF NOT EXISTS relationship_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des types d'institutions
CREATE TABLE IF NOT EXISTS institution_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des types de départements
CREATE TABLE IF NOT EXISTS department_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insertion des pays
INSERT INTO countries (code, name, region, display_order) VALUES
('CM', 'Cameroun', 'Afrique', 1),
('IT', 'Italie', 'Europe', 2),
('FR', 'France', 'Europe', 3),
('US', 'États-Unis', 'Amérique du Nord', 4),
('CA', 'Canada', 'Amérique du Nord', 5),
('GB', 'Royaume-Uni', 'Europe', 6),
('DE', 'Allemagne', 'Europe', 7),
('ES', 'Espagne', 'Europe', 8),
('BE', 'Belgique', 'Europe', 9),
('CH', 'Suisse', 'Europe', 10),
('SN', 'Sénégal', 'Afrique', 11),
('CI', 'Côte d\'Ivoire', 'Afrique', 12),
('MA', 'Maroc', 'Afrique', 13),
('TN', 'Tunisie', 'Afrique', 14),
('DZ', 'Algérie', 'Afrique', 15),
('NG', 'Nigéria', 'Afrique', 16),
('GH', 'Ghana', 'Afrique', 17),
('KE', 'Kenya', 'Afrique', 18),
('ZA', 'Afrique du Sud', 'Afrique', 19),
('EG', 'Égypte', 'Afrique', 20);

-- Insertion des types de certificats de langue
INSERT INTO language_certificate_types (code, name, language, description, available_levels, display_order) VALUES
-- Certificats français
('DELF_A1', 'DELF A1', 'Français', 'Diplôme d\'Études en Langue Française - Niveau A1', 'A1', 1),
('DELF_A2', 'DELF A2', 'Français', 'Diplôme d\'Études en Langue Française - Niveau A2', 'A2', 2),
('DELF_B1', 'DELF B1', 'Français', 'Diplôme d\'Études en Langue Française - Niveau B1', 'B1', 3),
('DELF_B2', 'DELF B2', 'Français', 'Diplôme d\'Études en Langue Française - Niveau B2', 'B2', 4),
('DALF_C1', 'DALF C1', 'Français', 'Diplôme Approfondi de Langue Française - Niveau C1', 'C1', 5),
('DALF_C2', 'DALF C2', 'Français', 'Diplôme Approfondi de Langue Française - Niveau C2', 'C2', 6),
('TCF', 'TCF', 'Français', 'Test de Connaissance du Français', 'A1,A2,B1,B2,C1,C2', 7),
('TEF', 'TEF', 'Français', 'Test d\'Évaluation de Français', 'A1,A2,B1,B2,C1,C2', 8),

-- Certificats anglais
('TOEFL', 'TOEFL', 'Anglais', 'Test of English as a Foreign Language', 'Beginner,Intermediate,Advanced', 9),
('IELTS', 'IELTS', 'Anglais', 'International English Language Testing System', 'A1,A2,B1,B2,C1,C2', 10),
('TOEIC', 'TOEIC', 'Anglais', 'Test of English for International Communication', 'Beginner,Intermediate,Advanced', 11),
('CAMBRIDGE_FCE', 'Cambridge FCE', 'Anglais', 'First Certificate in English', 'B2', 12),
('CAMBRIDGE_CAE', 'Cambridge CAE', 'Anglais', 'Certificate in Advanced English', 'C1', 13),
('CAMBRIDGE_CPE', 'Cambridge CPE', 'Anglais', 'Certificate of Proficiency in English', 'C2', 14),

-- Certificats italien
('CELI_A1', 'CELI A1', 'Italien', 'Certificazione di Conoscenza della Lingua Italiana - Niveau A1', 'A1', 15),
('CELI_A2', 'CELI A2', 'Italien', 'Certificazione di Conoscenza della Lingua Italiana - Niveau A2', 'A2', 16),
('CELI_B1', 'CELI B1', 'Italien', 'Certificazione di Conoscenza della Lingua Italiana - Niveau B1', 'B1', 17),
('CELI_B2', 'CELI B2', 'Italien', 'Certificazione di Conoscenza della Lingua Italiana - Niveau B2', 'B2', 18),
('CELI_C1', 'CELI C1', 'Italien', 'Certificazione di Conoscenza della Lingua Italiana - Niveau C1', 'C1', 19),
('CELI_C2', 'CELI C2', 'Italien', 'Certificazione di Conoscenza della Lingua Italiana - Niveau C2', 'C2', 20),
('CILS_A1', 'CILS A1', 'Italien', 'Certificazione di Italiano come Lingua Straniera - Niveau A1', 'A1', 21),
('CILS_A2', 'CILS A2', 'Italien', 'Certificazione di Italiano come Lingua Straniera - Niveau A2', 'A2', 22),
('CILS_B1', 'CILS B1', 'Italien', 'Certificazione di Italiano come Lingua Straniera - Niveau B1', 'B1', 23),
('CILS_B2', 'CILS B2', 'Italien', 'Certificazione di Italiano come Lingua Straniera - Niveau B2', 'B2', 24),
('CILS_C1', 'CILS C1', 'Italien', 'Certificazione di Italiano come Lingua Straniera - Niveau C1', 'C1', 25),
('CILS_C2', 'CILS C2', 'Italien', 'Certificazione di Italiano come Lingua Straniera - Niveau C2', 'C2', 26),
('PLIDA_A1', 'PLIDA A1', 'Italien', 'Progetto Lingua Italiana Dante Alighieri - Niveau A1', 'A1', 27),
('PLIDA_A2', 'PLIDA A2', 'Italien', 'Progetto Lingua Italiana Dante Alighieri - Niveau A2', 'A2', 28),
('PLIDA_B1', 'PLIDA B1', 'Italien', 'Progetto Lingua Italiana Dante Alighieri - Niveau B1', 'B1', 29),
('PLIDA_B2', 'PLIDA B2', 'Italien', 'Progetto Lingua Italiana Dante Alighieri - Niveau B2', 'B2', 30),
('PLIDA_C1', 'PLIDA C1', 'Italien', 'Progetto Lingua Italiana Dante Alighieri - Niveau C1', 'C1', 31),
('PLIDA_C2', 'PLIDA C2', 'Italien', 'Progetto Lingua Italiana Dante Alighieri - Niveau C2', 'C2', 32);

-- Insertion des niveaux d'éducation
INSERT INTO education_levels (code, name, description, level_order, display_order) VALUES
('BAC', 'Baccalauréat', 'Diplôme de fin d\'études secondaires', 1, 1),
('BAC_PLUS_1', 'Bac +1', 'Première année d\'études supérieures', 2, 2),
('BAC_PLUS_2', 'Bac +2', 'Deuxième année d\'études supérieures', 3, 3),
('LICENCE', 'Licence', 'Diplôme de premier cycle universitaire (3 ans)', 4, 4),
('MAITRISE', 'Maîtrise', 'Diplôme de deuxième cycle universitaire (4 ans)', 5, 5),
('MASTER', 'Master', 'Diplôme de deuxième cycle universitaire (5 ans)', 6, 6),
('MASTER_2', 'Master 2', 'Diplôme de deuxième cycle universitaire approfondi', 7, 7),
('DOCTORAT', 'Doctorat', 'Diplôme de troisième cycle universitaire (8+ ans)', 8, 8),
('BTS', 'BTS', 'Brevet de Technicien Supérieur', 3, 9),
('DUT', 'DUT', 'Diplôme Universitaire de Technologie', 3, 10),
('DEUG', 'DEUG', 'Diplôme d\'Études Universitaires Générales', 3, 11),
('CAP', 'CAP', 'Certificat d\'Aptitude Professionnelle', 1, 12),
('BEP', 'BEP', 'Brevet d\'Études Professionnelles', 1, 13);

-- Insertion des types de relations
INSERT INTO relationship_types (code, name, description, category, display_order) VALUES
-- Relations familiales
('PARENT', 'Parent', 'Père ou mère de l\'étudiant', 'FAMILLE', 1),
('TUTEUR', 'Tuteur légal', 'Tuteur légal de l\'étudiant', 'FAMILLE', 2),
('ONCLE', 'Oncle/Tante', 'Oncle ou tante de l\'étudiant', 'FAMILLE', 3),
('COUSIN', 'Cousin/Cousine', 'Cousin ou cousine de l\'étudiant', 'FAMILLE', 4),
('GRAND_PARENT', 'Grand-parent', 'Grand-père ou grand-mère de l\'étudiant', 'FAMILLE', 5),
('FRERE', 'Frère/Sœur', 'Frère ou sœur de l\'étudiant', 'FAMILLE', 6),

-- Relations de garantie
('GARANT_FINANCIER', 'Garant financier', 'Personne s\'engageant financièrement pour l\'étudiant', 'GARANT', 7),
('GARANT_MORAL', 'Garant moral', 'Personne s\'engageant moralement pour l\'étudiant', 'GARANT', 8),
('SPONSOR', 'Sponsor', 'Personne ou organisation sponsorisant l\'étudiant', 'GARANT', 9),

-- Autres relations
('AMI', 'Ami de la famille', 'Ami proche de la famille', 'AUTRE', 10),
('CONSEILLER', 'Conseiller', 'Conseiller académique ou professionnel', 'AUTRE', 11),
('AUTRE', 'Autre', 'Autre type de relation', 'AUTRE', 12);

-- Insertion des types d'institutions
INSERT INTO institution_types (code, name, description, display_order) VALUES
('UNIVERSITE', 'Université', 'Établissement d\'enseignement supérieur public ou privé', 1),
('ECOLE_LANGUE', 'École de langue', 'Établissement spécialisé dans l\'enseignement des langues', 2),
('AGENCE_VOYAGE', 'Agence de voyage', 'Agence spécialisée dans l\'organisation de voyages et séjours', 3),
('ASSURANCE', 'Compagnie d\'assurance', 'Compagnie d\'assurance proposant des produits pour étudiants', 4),
('BANQUE', 'Banque', 'Établissement bancaire proposant des services financiers', 5),
('CONSULAT', 'Consulat/Ambassade', 'Représentation diplomatique d\'un pays', 6),
('ORGANISME_FORMATION', 'Organisme de formation', 'Organisme proposant des formations professionnelles', 7),
('ASSOCIATION', 'Association', 'Association à but non lucratif', 8),
('FONDATION', 'Fondation', 'Fondation à but caritatif ou éducatif', 9),
('AUTRE', 'Autre', 'Autre type d\'institution', 10);

-- Insertion des types de départements
INSERT INTO department_types (code, name, description, display_order) VALUES
('VALIDATION', 'Validation des documents', 'Service chargé de la validation et vérification des documents', 1),
('SUPPORT', 'Support client', 'Service d\'assistance et de support aux utilisateurs', 2),
('ADMIN', 'Administration', 'Service administratif et de gestion', 3),
('FINANCE', 'Finance', 'Service financier et comptable', 4),
('RH', 'Ressources Humaines', 'Service des ressources humaines', 5),
('TECHNIQUE', 'Technique', 'Service technique et informatique', 6),
('COMMERCIAL', 'Commercial', 'Service commercial et marketing', 7),
('JURIDIQUE', 'Juridique', 'Service juridique et légal', 8),
('PARTENARIAT', 'Partenariat', 'Service de gestion des partenaires', 9),
('QUALITE', 'Qualité', 'Service de contrôle qualité', 10);
