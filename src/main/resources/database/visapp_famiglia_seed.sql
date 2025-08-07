
USE visapp_famiglia;

-- Seed : roles
INSERT INTO roles (name) VALUES 
('ROLE_ETUDIANT'), 
('ROLE_PARENT'), 
('ROLE_GARANT'), 
('ROLE_AGENT'), 
('ROLE_STRUCTURE'), 
('ROLE_ADMIN');

-- Seed : users
INSERT INTO users (id, email, password, full_name, birth_date, profile_type, is_verified, is_premium)
VALUES 
(1, 'etudiant1@example.com', 'hashed_pwd_1', 'Jean Etudiant', '2004-05-15', 'ETUDIANT', TRUE, TRUE),
(2, 'parent1@example.com', 'hashed_pwd_2', 'Marie Parent', '1980-03-20', 'PARENT', TRUE, FALSE),
(3, 'garant1@example.com', 'hashed_pwd_3', 'Paul Garant', '1975-07-10', 'GARANT', TRUE, FALSE),
(4, 'agent1@example.com', 'hashed_pwd_4', 'Agent Valideur', '1985-09-01', 'AGENT', TRUE, FALSE),
(5, 'structure1@example.com', 'hashed_pwd_5', 'Université Douala', '1970-01-01', 'STRUCTURE', TRUE, FALSE),
(6, 'admin@example.com', 'hashed_pwd_6', 'Super Admin', '1972-02-02', 'ADMIN', TRUE, FALSE);

-- Seed : user_roles
INSERT INTO user_roles (user_id, role_id) VALUES 
(1, 1), -- Étudiant -> ROLE_ETUDIANT
(2, 2), -- Parent -> ROLE_PARENT
(3, 3), -- Garant -> ROLE_GARANT
(4, 4), -- Agent -> ROLE_AGENT
(5, 5), -- Structure -> ROLE_STRUCTURE
(6, 6); -- Admin -> ROLE_ADMIN

-- Seed : premium_services
INSERT INTO premium_services (name, price, description) VALUES 
('Bourse d'études', 0.00, 'Demande de bourse pour les étudiants méritants.'),
('Assurance santé', 49.99, 'Couverture santé internationale pour les étudiants.'),
('Billet avion étudiant', 199.99, 'Réservation de billet à tarif réduit.'),
('Rendez-vous ambassade', 15.00, 'Prise de RDV via agence partenaire.');

-- Seed : documents
INSERT INTO documents (id, user_id, type, file_name, file_path, file_hash, is_validated, validated_by)
VALUES 
(1001, 1, 'CERTIFICAT_LANGUE', 'certificat_b2.pdf', '/files/certificat_b2.pdf', 'abc123', TRUE, 4),
(1002, 1, 'ADMISSION', 'admission.pdf', '/files/admission.pdf', 'def456', TRUE, 4);

-- Seed : visa_applications
INSERT INTO visa_applications (id, student_id, language_cert_id, admission_doc_id, status, updated_by)
VALUES 
(2001, 1, 1001, 1002, 'VALIDE', 4);

-- Seed : forum_threads
INSERT INTO forum_threads (id, title, created_by) VALUES 
(3001, 'Comment constituer le dossier visa ?', 1);

-- Seed : forum_posts
INSERT INTO forum_posts (id, thread_id, content, created_by) VALUES 
(4001, 3001, 'Il faut bien valider son certificat de langue et le scan du passeport.', 4);

-- Seed : notifications
INSERT INTO notifications (id, user_id, title, message, type, is_read)
VALUES 
(5001, 1, 'Validation de document', 'Votre certificat de langue a été validé.', 'DOCUMENT', FALSE);

-- Seed : countries
INSERT INTO countries (name) VALUES ('Cameroun'), ('Italie'), ('France');

-- Seed : languages
INSERT INTO languages (code, name) VALUES ('fr', 'Français'), ('en', 'Anglais'), ('it', 'Italien');
