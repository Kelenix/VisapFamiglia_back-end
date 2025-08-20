-- V3__Add_user_names.sql
-- Ajout des colonnes firstName et lastName à la table users

ALTER TABLE users
ADD COLUMN IF NOT EXISTS first_name VARCHAR(100) NOT NULL DEFAULT 'Prénom' AFTER password_hash,
ADD COLUMN IF NOT EXISTS last_name VARCHAR(100) NOT NULL DEFAULT 'Nom' AFTER first_name;

-- Mise à jour des utilisateurs existants avec des valeurs par défaut
UPDATE users SET
    first_name = 'Prénom' WHERE first_name IS NULL OR first_name = '';
UPDATE users SET
    last_name = 'Nom' WHERE last_name IS NULL OR last_name = '';
