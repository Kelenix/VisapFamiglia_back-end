-- V1__Complete_schema_and_test_data.sql
-- Schéma complet et données de test pour VisApp Famiglia
-- Ce fichier remplace tous les fichiers V1 à V6

-- =====================================================
-- CRÉATION DES TABLES
-- =====================================================

-- Users table
CREATE TABLE users (
    id CHAR(36) PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    preferred_locale VARCHAR(10) DEFAULT 'fr',
    premium_active BOOLEAN DEFAULT FALSE,
    email_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- User roles junction table
CREATE TABLE user_roles (
    user_id CHAR(36) NOT NULL,
    role_name VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role_name),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Student profiles
CREATE TABLE student_profiles (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birth_date DATE NOT NULL,
    birth_country VARCHAR(100) NOT NULL,
    visa_deposit_country VARCHAR(100) NOT NULL,
    language_level VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Visa dossiers
CREATE TABLE visa_dossiers (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    dossier_number VARCHAR(50) UNIQUE,
    status VARCHAR(50) DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Documents
CREATE TABLE documents (
    id CHAR(36) PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    file_hash VARCHAR(64) NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    uploaded_by CHAR(36) NOT NULL,
    verified_by CHAR(36),
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by) REFERENCES users(id) ON DELETE SET NULL
);

-- Document assignments (many-to-many between documents and dossiers)
CREATE TABLE document_assignments (
    id CHAR(36) PRIMARY KEY,
    document_id CHAR(36) NOT NULL,
    dossier_id CHAR(36) NOT NULL,
    assignment_type VARCHAR(50) NOT NULL, -- 'CERTIFICATE', 'ADMISSION', 'VISA_DOC'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    FOREIGN KEY (dossier_id) REFERENCES visa_dossiers(id) ON DELETE CASCADE
);

-- Parent links
CREATE TABLE parent_links (
    id CHAR(36) PRIMARY KEY,
    parent_id CHAR(36) NOT NULL,
    child_id CHAR(36) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (child_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Guarantor assignments
CREATE TABLE guarantor_assignments (
    id CHAR(36) PRIMARY KEY,
    dossier_id CHAR(36) NOT NULL,
    guarantor_id CHAR(36) NOT NULL,
    status VARCHAR(50) DEFAULT 'ASSIGNED',
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dossier_id) REFERENCES visa_dossiers(id) ON DELETE CASCADE,
    FOREIGN KEY (guarantor_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Notifications table
CREATE TABLE notifications (
    id CHAR(36) PRIMARY KEY,
    recipient_id CHAR(36) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'UNREAD',
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    category VARCHAR(100) NOT NULL,
    action_url VARCHAR(500),
    related_entity_type VARCHAR(50),
    related_entity_id VARCHAR(100),
    metadata TEXT,
    scheduled_at TIMESTAMP NULL,
    sent_at TIMESTAMP NULL,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Forum posts
CREATE TABLE forum_posts (
    id CHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    author_id CHAR(36) NOT NULL,
    status VARCHAR(20) DEFAULT 'PUBLISHED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Forum comments
CREATE TABLE forum_comments (
    id CHAR(36) PRIMARY KEY,
    content TEXT NOT NULL,
    author_id CHAR(36) NOT NULL,
    post_id CHAR(36) NOT NULL,
    parent_comment_id CHAR(36),
    status VARCHAR(20) DEFAULT 'PUBLISHED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES forum_posts(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_comment_id) REFERENCES forum_comments(id) ON DELETE CASCADE
);

-- Language certificates
CREATE TABLE language_certificates (
    id CHAR(36) PRIMARY KEY,
    student_profile_id CHAR(36) NOT NULL,
    certificate_type VARCHAR(50) NOT NULL, -- 'CELI', 'CILS', 'PLIDA', 'DITALs', 'CERT.IT', 'ENGLISH'
    level VARCHAR(20) NOT NULL, -- 'A1', 'A2', 'B1', 'B2', 'C1', 'C2'
    score VARCHAR(20),
    issue_date DATE NOT NULL,
    expiry_date DATE,
    issuing_organization VARCHAR(255),
    certificate_number VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_profile_id) REFERENCES student_profiles(id) ON DELETE CASCADE
);

-- Admission requests
CREATE TABLE admission_requests (
    id CHAR(36) PRIMARY KEY,
    student_profile_id CHAR(36) NOT NULL,
    university_name VARCHAR(255) NOT NULL,
    course_name VARCHAR(255) NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING', -- 'PENDING', 'APPROVED', 'REJECTED'
    admission_date DATE,
    rejection_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_profile_id) REFERENCES student_profiles(id) ON DELETE CASCADE
);

-- =====================================================
-- CRÉATION DES INDEX
-- =====================================================

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_student_profiles_user_id ON student_profiles(user_id);
CREATE INDEX idx_visa_dossiers_user_id ON visa_dossiers(user_id);
CREATE INDEX idx_documents_uploaded_by ON documents(uploaded_by);
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_document_assignments_dossier_id ON document_assignments(dossier_id);
CREATE INDEX idx_parent_links_parent_id ON parent_links(parent_id);
CREATE INDEX idx_parent_links_child_id ON parent_links(child_id);
CREATE INDEX idx_guarantor_assignments_guarantor_id ON guarantor_assignments(guarantor_id);
CREATE INDEX idx_notifications_recipient_id ON notifications(recipient_id);
CREATE INDEX idx_notifications_status ON notifications(status);
CREATE INDEX idx_notifications_type ON notifications(type);
CREATE INDEX idx_notifications_priority ON notifications(priority);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
CREATE INDEX idx_notifications_scheduled_at ON notifications(scheduled_at);
CREATE INDEX idx_notifications_related_entity ON notifications(related_entity_type, related_entity_id);
CREATE INDEX idx_forum_posts_author_id ON forum_posts(author_id);
CREATE INDEX idx_forum_posts_status ON forum_posts(status);
CREATE INDEX idx_forum_comments_post_id ON forum_comments(post_id);
CREATE INDEX idx_forum_comments_author_id ON forum_comments(author_id);
CREATE INDEX idx_language_certificates_student_profile_id ON language_certificates(student_profile_id);
CREATE INDEX idx_admission_requests_student_profile_id ON admission_requests(student_profile_id);

-- =====================================================
-- INSERTION DES DONNÉES DE TEST
-- =====================================================

-- Insérer tous les utilisateurs de test
INSERT INTO users (id, email, password_hash, preferred_locale, premium_active, email_verified) VALUES
-- Admin
('550e8400-e29b-41d4-a716-446655440001', 'admin@visapp.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', true, true),
-- Agent VisApp
('550e8400-e29b-41d4-a716-446655440002', 'agent@visapp.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', true, true),
-- Étudiant
('550e8400-e29b-41d4-a716-446655440003', 'etudiant@test.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', false, true),
-- Parent/Tuteur
('550e8400-e29b-41d4-a716-446655440004', 'parent@test.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', false, true),
-- Garant/Conseiller
('550e8400-e29b-41d4-a716-446655440005', 'garant@test.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', false, true),
-- Structure/Établissement
('550e8400-e29b-41d4-a716-446655440006', 'structure@test.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', false, true),
-- Étudiant 2 (pour tester les liens)
('550e8400-e29b-41d4-a716-446655440007', 'etudiant2@test.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'en', false, true),
-- Parent 2
('550e8400-e29b-41d4-a716-446655440008', 'parent2@test.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'it', false, true),
-- Agent 2
('550e8400-e29b-41d4-a716-446655440009', 'agent2@visapp.com', '$2a$10$oQ2PEoSeHAKJD.jFASVLB.JQHqXywcAnhsmg3cJFRvm36tPllRjfq', 'fr', true, true);

-- Assigner les rôles à tous les utilisateurs
INSERT INTO user_roles (user_id, role_name) VALUES
-- Admin (tous les rôles)
('550e8400-e29b-41d4-a716-446655440001', 'ROLE_ADMIN'),
('550e8400-e29b-41d4-a716-446655440001', 'ROLE_AGENT'),
('550e8400-e29b-41d4-a716-446655440001', 'ROLE_ETUDIANT'),
('550e8400-e29b-41d4-a716-446655440001', 'ROLE_PARENT'),
('550e8400-e29b-41d4-a716-446655440001', 'ROLE_GARANT'),
('550e8400-e29b-41d4-a716-446655440001', 'ROLE_STRUCTURE'),

-- Agent VisApp
('550e8400-e29b-41d4-a716-446655440002', 'ROLE_AGENT'),
('550e8400-e29b-41d4-a716-446655440002', 'ROLE_ETUDIANT'), -- Peut aussi être étudiant

-- Agent 2
('550e8400-e29b-41d4-a716-446655440009', 'ROLE_AGENT'),

-- Étudiant
('550e8400-e29b-41d4-a716-446655440003', 'ROLE_ETUDIANT'),

-- Étudiant 2
('550e8400-e29b-41d4-a716-446655440007', 'ROLE_ETUDIANT'),

-- Parent/Tuteur
('550e8400-e29b-41d4-a716-446655440004', 'ROLE_PARENT'),
('550e8400-e29b-41d4-a716-446655440004', 'ROLE_ETUDIANT'), -- Peut aussi être étudiant

-- Parent 2
('550e8400-e29b-41d4-a716-446655440008', 'ROLE_PARENT'),

-- Garant/Conseiller
('550e8400-e29b-41d4-a716-446655440005', 'ROLE_GARANT'),
('550e8400-e29b-41d4-a716-446655440005', 'ROLE_ETUDIANT'), -- Peut aussi être étudiant

-- Structure/Établissement
('550e8400-e29b-41d4-a716-446655440006', 'ROLE_STRUCTURE'),
('550e8400-e29b-41d4-a716-446655440006', 'ROLE_AGENT'); -- Peut aussi avoir un agent

-- Insérer les profils étudiants
INSERT INTO student_profiles (id, user_id, first_name, last_name, birth_date, birth_country, visa_deposit_country, language_level) VALUES
('550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440003', 'Jean', 'Dupont', '2000-05-15', 'Cameroun', 'Italie', 'B2'),
('550e8400-e29b-41d4-a716-446655440011', '550e8400-e29b-41d4-a716-446655440007', 'Maria', 'Rossi', '1999-08-22', 'Sénégal', 'Italie', 'C1'),
('550e8400-e29b-41d4-a716-446655440012', '550e8400-e29b-41d4-a716-446655440004', 'Pierre', 'Martin', '1985-03-10', 'France', 'Italie', 'B1'),
('550e8400-e29b-41d4-a716-446655440013', '550e8400-e29b-41d4-a716-446655440005', 'Sophie', 'Bernard', '1988-12-05', 'Belgique', 'Italie', 'B2');

-- Insérer les dossiers de visa
INSERT INTO visa_dossiers (id, user_id, dossier_number, status) VALUES
('550e8400-e29b-41d4-a716-446655440014', '550e8400-e29b-41d4-a716-446655440003', 'VD-2024-001', 'DRAFT'),
('550e8400-e29b-41d4-a716-446655440015', '550e8400-e29b-41d4-a716-446655440007', 'VD-2024-002', 'SUBMITTED'),
('550e8400-e29b-41d4-a716-446655440016', '550e8400-e29b-41d4-a716-446655440004', 'VD-2024-003', 'UNDER_REVIEW');

-- Insérer les liens parent-enfant
INSERT INTO parent_links (id, parent_id, child_id, status) VALUES
('550e8400-e29b-41d4-a716-446655440017', '550e8400-e29b-41d4-a716-446655440004', '550e8400-e29b-41d4-a716-446655440003', 'VERIFIED'),
('550e8400-e29b-41d4-a716-446655440018', '550e8400-e29b-41d4-a716-446655440008', '550e8400-e29b-41d4-a716-446655440007', 'PENDING');

-- Insérer les assignations de garants
INSERT INTO guarantor_assignments (id, dossier_id, guarantor_id, status) VALUES
('550e8400-e29b-41d4-a716-446655440019', '550e8400-e29b-41d4-a716-446655440014', '550e8400-e29b-41d4-a716-446655440005', 'ASSIGNED'),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440015', '550e8400-e29b-41d4-a716-446655440005', 'PENDING');

-- Insérer quelques documents de test
INSERT INTO documents (id, filename, original_filename, content_type, file_size, file_hash, document_type, status, uploaded_by) VALUES
('550e8400-e29b-41d4-a716-446655440021', 'certificat_jean_dupont.pdf', 'certificat_jean_dupont.pdf', 'application/pdf', 1024000, 'abc123hash', 'LANGUAGE_CERTIFICATE', 'VERIFIED', '550e8400-e29b-41d4-a716-446655440003'),
('550e8400-e29b-41d4-a716-446655440022', 'passeport_jean_dupont.pdf', 'passeport_jean_dupont.pdf', 'application/pdf', 2048000, 'def456hash', 'PASSPORT', 'PENDING', '550e8400-e29b-41d4-a716-446655440003'),
('550e8400-e29b-41d4-a716-446655440023', 'certificat_maria_rossi.pdf', 'certificat_maria_rossi.pdf', 'application/pdf', 1536000, 'ghi789hash', 'LANGUAGE_CERTIFICATE', 'VERIFIED', '550e8400-e29b-41d4-a716-446655440007');

-- Assigner les documents aux dossiers
INSERT INTO document_assignments (id, document_id, dossier_id, assignment_type) VALUES
('550e8400-e29b-41d4-a716-446655440024', '550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440014', 'CERTIFICATE'),
('550e8400-e29b-41d4-a716-446655440025', '550e8400-e29b-41d4-a716-446655440022', '550e8400-e29b-41d4-a716-446655440014', 'VISA_DOC'),
('550e8400-e29b-41d4-a716-446655440026', '550e8400-e29b-41d4-a716-446655440023', '550e8400-e29b-41d4-a716-446655440015', 'CERTIFICATE');

-- Insérer quelques notifications de test
INSERT INTO notifications (id, recipient_id, title, message, type, channel, status, priority, category) VALUES
('550e8400-e29b-41d4-a716-446655440027', '550e8400-e29b-41d4-a716-446655440003', 'Bienvenue sur VisApp Famiglia', 'Votre compte a été créé avec succès !', 'WELCOME', 'IN_APP', 'READ', 'MEDIUM', 'SYSTEM'),
('550e8400-e29b-41d4-a716-446655440028', '550e8400-e29b-41d4-a716-446655440003', 'Profil étudiant incomplet', 'Veuillez compléter votre profil étudiant pour continuer', 'REMINDER', 'IN_APP', 'UNREAD', 'HIGH', 'PROFILE'),
('550e8400-e29b-41d4-a716-446655440029', '550e8400-e29b-41d4-a716-446655440003', 'Certificat linguistique requis', 'Vous devez fournir un certificat B2 ou contacter un responsable VisApp', 'REMINDER', 'IN_APP', 'UNREAD', 'HIGH', 'CERTIFICATES');

-- Insérer quelques posts de forum de test
INSERT INTO forum_posts (id, title, content, author_id, status) VALUES
('550e8400-e29b-41d4-a716-446655440030', 'Conseils pour les étudiants africains', 'Bonjour à tous ! Je suis étudiant camerounais et j\'aimerais partager mon expérience...', '550e8400-e29b-41d4-a716-446655440003', 'PUBLISHED'),
('550e8400-e29b-41d4-a716-446655440031', 'Logement à Milan', 'Quelqu\'un peut me recommander des résidences étudiantes abordables à Milan ?', '550e8400-e29b-41d4-a716-446655440007', 'PUBLISHED');

-- Insérer quelques commentaires de test
INSERT INTO forum_comments (id, content, author_id, post_id, status) VALUES
('550e8400-e29b-41d4-a716-446655440032', 'Excellents conseils ! Merci pour le partage.', '550e8400-e29b-41d4-a716-446655440007', '550e8400-e29b-41d4-a716-446655440030', 'PUBLISHED'),
('550e8400-e29b-41d4-a716-446655440033', 'Je recommande la résidence universitaire de Città Studi !', '550e8400-e29b-41d4-a716-446655440002', '550e8400-e29b-41d4-a716-446655440031', 'PUBLISHED');

-- Insérer quelques certificats de langue de test
INSERT INTO language_certificates (id, student_profile_id, certificate_type, level, score, issue_date, expiry_date, issuing_organization, certificate_number) VALUES
('550e8400-e29b-41d4-a716-446655440034', '550e8400-e29b-41d4-a716-446655440010', 'CELI', 'B2', '85/100', '2024-01-15', '2026-01-15', 'Università per Stranieri di Perugia', 'CELI-2024-001'),
('550e8400-e29b-41d4-a716-446655440035', '550e8400-e29b-41d4-a716-446655440011', 'CILS', 'C1', '92/100', '2024-02-20', '2026-02-20', 'Università per Stranieri di Siena', 'CILS-2024-002');

-- Insérer quelques demandes d'admission de test
INSERT INTO admission_requests (id, student_profile_id, university_name, course_name, academic_year, status) VALUES
('550e8400-e29b-41d4-a716-446655440036', '550e8400-e29b-41d4-a716-446655440010', 'Università degli Studi di Milano', 'Ingegneria Informatica', '2024-2025', 'APPROVED'),
('550e8400-e29b-41d4-a716-446655440037', '550e8400-e29b-41d4-a716-446655440011', 'Politecnico di Milano', 'Design della Comunicazione', '2024-2025', 'PENDING');