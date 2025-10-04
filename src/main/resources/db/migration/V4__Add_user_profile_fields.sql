-- Migration pour ajouter les nouveaux champs de profil étudiant
-- Ces champs correspondent aux données du formulaire de profil utilisateur

-- Ajouter les nouveaux champs à la table student_profiles
ALTER TABLE student_profiles 
ADD COLUMN current_study_level VARCHAR(100) NULL COMMENT 'Niveau d\'études actuel de l\'étudiant',
ADD COLUMN preferred_language VARCHAR(10) NULL COMMENT 'Langue préférée de l\'étudiant',
ADD COLUMN phone VARCHAR(20) NULL COMMENT 'Numéro de téléphone de l\'étudiant',
ADD COLUMN address TEXT NULL COMMENT 'Adresse complète de l\'étudiant',
ADD COLUMN city VARCHAR(100) NULL COMMENT 'Ville de résidence de l\'étudiant',
ADD COLUMN country_of_residence VARCHAR(100) NULL COMMENT 'Pays de résidence de l\'étudiant';

-- Ajouter des index pour optimiser les recherches
CREATE INDEX idx_student_profiles_phone ON student_profiles(phone);
CREATE INDEX idx_student_profiles_city ON student_profiles(city);
CREATE INDEX idx_student_profiles_country_of_residence ON student_profiles(country_of_residence);

-- Commentaires sur les colonnes
ALTER TABLE student_profiles MODIFY COLUMN phone VARCHAR(20) NULL COMMENT 'Numéro de téléphone au format international (ex: +237 6 12 34 56 78)';
ALTER TABLE student_profiles MODIFY COLUMN address TEXT NULL COMMENT 'Adresse complète pour la correspondance officielle';
ALTER TABLE student_profiles MODIFY COLUMN city VARCHAR(100) NULL COMMENT 'Ville de résidence pour la géolocalisation';
ALTER TABLE student_profiles MODIFY COLUMN country_of_residence VARCHAR(100) NULL COMMENT 'Pays de résidence pour la juridiction et les visas';
