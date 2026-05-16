package it.vistafamiglia.user.repository;

import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour la gestion des utilisateurs en base de données
 *
 * Cette interface étend JpaRepository pour fournir les opérations CRUD
 * de base sur l'entité User. Elle inclut également des méthodes
 * personnalisées pour des requêtes spécifiques au domaine métier.
 *
 * Fonctionnalités fournies par JpaRepository :
 * - save() : Sauvegarde et mise à jour d'utilisateurs
 * - findById() : Recherche par identifiant UUID
 * - findAll() : Récupération de tous les utilisateurs
 * - delete() : Suppression d'utilisateurs
 * - count() : Comptage des utilisateurs
 * - existsById() : Vérification d'existence par ID
 *
 * Méthodes personnalisées :
 * - findByEmail() : Recherche par email avec chargement des rôles
 * - existsByEmail() : Vérification d'existence par email
 *
 * Utilise Spring Data JPA pour :
 * - Génération automatique des implémentations
 * - Optimisation des requêtes
 * - Gestion des transactions
 * - Support des requêtes personnalisées
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {


    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);

    /**
     * Vérifie si un utilisateur existe avec l'email spécifié
     *
     * Cette méthode est générée automatiquement par Spring Data JPA
     * basée sur la convention de nommage. Elle est utilisée pour :
     * - Validation lors de l'inscription (éviter les doublons)
     * - Vérification d'existence avant certaines opérations
     * - Contrôle de l'unicité des emails
     *
     * Performance :
     * - Génère une requête SQL optimisée (SELECT COUNT)
     * - Plus efficace que findByEmail().isPresent()
     * - Index recommandé sur la colonne email
     *
     * @param email L'adresse email à vérifier
     * @return true si un utilisateur existe avec cet email, false sinon
     */
    boolean existsByEmail(String email);

    /**
     * Vérifie si un utilisateur existe avec le code secret spécifié
     *
     * @param secretCode Le code secret à vérifier
     * @return true si un utilisateur existe avec ce code secret, false sinon
     */
    boolean existsBySecretCode(String secretCode);

    /**
     * Récupère tous les utilisateurs ayant le rôle ROLE_GARANT
     *
     * @return Liste des utilisateurs garants
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r = it.vistafamiglia.user.entity.RoleName.ROLE_GARANT")
    List<User> findAllGuarantors();

    /**
     * Compte le nombre d'utilisateurs ayant un rôle spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Générer des statistiques par rôle d'utilisateur</li>
     *   <li>Calculer les métriques pour les tableaux de bord</li>
     *   <li>Fournir des informations de reporting</li>
     *   <li>Optimiser les performances des requêtes de comptage</li>
     * </ul></p>
     *
     * @param role Le rôle à rechercher
     * @return Nombre d'utilisateurs ayant le rôle spécifié
     */
    long countByRolesContaining(it.vistafamiglia.user.entity.RoleName role);

    /**
     * Récupère tous les utilisateurs ayant un rôle spécifique.
     *
     * @param role Le rôle à rechercher
     * @return Liste des utilisateurs ayant ce rôle
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r = :role")
    List<User> findByRolesContaining(@Param("role") it.vistafamiglia.user.entity.RoleName role);

    /**
     * Récupère tous les utilisateurs premium avec un rôle spécifique
     *
     * @param role Le rôle à rechercher
     * @return Liste des utilisateurs premium avec le rôle spécifié
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE u.premiumActive = true AND r = :role")
    List<User> findByPremiumActiveTrueAndRolesContaining(@Param("role") it.vistafamiglia.user.entity.RoleName role);

    /** Compte les utilisateurs soft-deleted */
    long countByDeletedTrue();

    /** Trouve les utilisateurs soft-deleted (admin) */
    List<User> findByDeletedTrue();

    /** Trouve les utilisateurs actifs (non supprimés) par rôle */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r = :role AND (u.deleted IS NULL OR u.deleted = false)")
    List<User> findActiveByRole(@Param("role") it.vistafamiglia.user.entity.RoleName role);
}
