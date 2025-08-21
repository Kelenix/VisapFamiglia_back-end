package it.vistafamiglia.vistafamilgia.user.conroller;

/**
 * Contrôleur REST pour la gestion administrative des utilisateurs.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux administrateurs de gérer
 * les utilisateurs du système VisApp Famiglia. Il fournit des fonctionnalités
 * pour lister les utilisateurs, filtrer par rôle et modifier les rôles des utilisateurs.</p>
 *
 * <p>Les endpoints sont sécurisés et nécessitent une authentification JWT valide
 * avec le rôle ADMIN. Cette restriction garantit que seuls les administrateurs
 * peuvent accéder aux fonctionnalités de gestion des utilisateurs.</p>
 *
 * <p>Le contrôleur utilise des opérations de filtrage et de mapping pour traiter
 * les données et retourner des DTOs appropriés, respectant ainsi les bonnes
 * pratiques de séparation des couches.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see /User
 * @see /UserDto
 * @see /RoleName
 * @see /UserMapper
 */
public class UserAdminController {
}
