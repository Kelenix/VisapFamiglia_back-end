-- Migration pour ajouter les détails du diplôme B2 dans la table student_onboarding
-- Version: V6
-- Description: Ajoute les champs pour stocker le type, score et nom de fichier du diplôme B2

-- Ajouter les colonnes pour les détails du diplôme B2
ALTER TABLE student_onboarding 
ADD COLUMN b2_certificate_type VARCHAR(100),
ADD COLUMN b2_certificate_score VARCHAR(50),
ADD COLUMN b2_certificate_filename VARCHAR(255);
