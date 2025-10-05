-- Migration V5: Ajout du système d'onboarding des étudiants
-- Cette migration ajoute les tables et colonnes nécessaires pour gérer
-- le processus d'onboarding des étudiants avec validation du diplôme B2

-- 1. Ajouter les colonnes pour le diplôme B2 dans la table student_profiles
ALTER TABLE student_profiles
ADD COLUMN b2_certificate_provided BOOLEAN DEFAULT FALSE,
ADD COLUMN b2_certificate_validated BOOLEAN DEFAULT FALSE,
ADD COLUMN b2_certificate_filename VARCHAR(255),
ADD COLUMN b2_certificate_type VARCHAR(100),
ADD COLUMN b2_certificate_score VARCHAR(50);

-- 2. Créer la table student_onboarding pour gérer les étapes d'onboarding
CREATE TABLE student_onboarding (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    current_step VARCHAR(50) NOT NULL,
    b2_certificate_provided BOOLEAN DEFAULT FALSE,
    b2_certificate_validated BOOLEAN DEFAULT FALSE,
    b2_certificate_submitted_at TIMESTAMP NULL,
    b2_certificate_validated_at TIMESTAMP NULL,
    validation_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_student_onboarding_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT uk_student_onboarding_user
        UNIQUE (user_id)
);

-- 3. Créer un index sur current_step pour les requêtes de filtrage
CREATE INDEX idx_student_onboarding_step ON student_onboarding(current_step);

-- 4. Créer un index sur b2_certificate_validated pour les requêtes de validation
CREATE INDEX idx_student_onboarding_b2_validated ON student_onboarding(b2_certificate_validated);

-- 5. Insérer les données d'onboarding pour les étudiants existants
-- (Ceci initialise le processus d'onboarding pour les étudiants déjà présents)
INSERT INTO student_onboarding (user_id, current_step, b2_certificate_provided, b2_certificate_validated, created_at, updated_at)
SELECT
    u.id,
    CASE
        WHEN sp.language_level = 'B2' AND sp.b2_certificate_provided = TRUE AND sp.b2_certificate_validated = TRUE
        THEN 'ONBOARDING_COMPLETED'
        WHEN sp.b2_certificate_provided = TRUE AND sp.b2_certificate_validated = FALSE
        THEN 'LANGUAGE_CERTIFICATE_PENDING'
        ELSE 'ACCOUNT_CREATED'
    END as current_step,
    COALESCE(sp.b2_certificate_provided, FALSE) as b2_certificate_provided,
    COALESCE(sp.b2_certificate_validated, FALSE) as b2_certificate_validated,
    NOW() as created_at,
    NOW() as updated_at
FROM users u
INNER JOIN student_profiles sp ON u.id = sp.user_id
WHERE u.id IN (
    SELECT DISTINCT ur.user_id
    FROM user_roles ur
    WHERE ur.role_name = 'ROLE_ETUDIANT'
);

-- 6. Mettre à jour les colonnes b2_certificate_* dans student_profiles pour les étudiants existants
-- (Si des étudiants ont déjà un niveau de langue B2, on considère qu'ils ont le diplôme)
UPDATE student_profiles
SET
    b2_certificate_provided = CASE
        WHEN language_level = 'B2' THEN TRUE
        ELSE FALSE
    END,
    b2_certificate_validated = CASE
        WHEN language_level = 'B2' THEN TRUE
        ELSE FALSE
    END
WHERE language_level = 'B2';

-- 7. Ajouter des commentaires pour la documentation
ALTER TABLE student_profiles
COMMENT = 'Table des profils étudiants avec gestion du diplôme B2';

ALTER TABLE student_onboarding
COMMENT = 'Table de gestion du processus d''onboarding des étudiants';

-- 8. Créer une vue pour faciliter les requêtes d'onboarding
CREATE VIEW v_student_onboarding_status AS
SELECT
    u.id as user_id,
    u.email,
    u.first_name,
    u.last_name,
    so.current_step,
    so.b2_certificate_provided,
    so.b2_certificate_validated,
    so.b2_certificate_submitted_at,
    so.b2_certificate_validated_at,
    so.validation_notes,
    CASE
        WHEN so.current_step = 'ONBOARDING_COMPLETED' AND so.b2_certificate_validated = TRUE
        THEN TRUE
        ELSE FALSE
    END as can_access_dashboard,
    CASE
        WHEN so.current_step = 'ACCOUNT_CREATED' OR
             (so.current_step = 'LANGUAGE_CERTIFICATE_PENDING' AND so.b2_certificate_validated = FALSE)
        THEN TRUE
        ELSE FALSE
    END as is_blocked_waiting_b2
FROM users u
INNER JOIN student_onboarding so ON u.id = so.user_id
WHERE u.id IN (
    SELECT DISTINCT ur.user_id
    FROM user_roles ur
    WHERE ur.role_name = 'ROLE_ETUDIANT'
);
