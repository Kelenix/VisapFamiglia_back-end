-- Migration pour ajouter les colonnes image_url et website_url à la table institution_types

ALTER TABLE institution_types 
ADD COLUMN image_url VARCHAR(500) NULL,
ADD COLUMN website_url VARCHAR(500) NULL;

