-- V8__Add_account_activated_to_users.sql
-- Ajoute la colonne account_activated pour gérer l'activation des comptes garant

ALTER TABLE users 
ADD COLUMN account_activated BOOLEAN DEFAULT TRUE;

-- Mettre tous les garants existants comme inactifs (ils devront être activés par l'admin)
UPDATE users u
INNER JOIN user_roles ur ON u.id = ur.user_id
SET u.account_activated = FALSE
WHERE ur.role_name = 'ROLE_GARANT';

