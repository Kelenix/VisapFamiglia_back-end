-- Ajouter l'utilisateur administrateur
-- Note: Le mot de passe sera haché automatiquement par Spring Security au premier login
INSERT INTO users (
    email,
    password_hash,
    first_name,
    last_name,
    email_verified,
    preferred_locale,
    premium_active,
    created_at,
    updated_at
) VALUES (
    'admin@vistafamiglia.com',
    'Admin123!', -- Mot de passe en clair, sera haché par Spring Security
    'Administrateur',
    'Système',
    true,
    'fr',
    true,
    NOW(),
    NOW()
);

-- Récupérer l'ID de l'utilisateur créé
SET @admin_user_id = LAST_INSERT_ID();

-- Ajouter le rôle ADMIN
INSERT INTO user_roles (user_id, role_name) VALUES (@admin_user_id, 'ROLE_ADMIN');
