package it.vistafamiglia.vistafamilgia.user.repository;

import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Recherche un utilisateur par son email avec chargement des rôles
     *
     * Cette méthode utilise une requête JPQL personnalisée avec :
     * - LEFT JOIN FETCH pour charger les rôles en une seule requête
     * - Optimisation des performances (évite le problème N+1)
     * - Retour Optional pour gérer les cas où l'utilisateur n'existe pas
     *
     * Utilisation principale :
     * - Authentification des utilisateurs (UserDetailsService)
     * - Vérification d'unicité des emails
     * - Recherche d'utilisateurs pour les opérations métier
     *
     * @param email L'adresse email de l'utilisateur à rechercher
     * @return Optional contenant l'utilisateur s'il existe, Optional.empty() sinon
     */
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
     * Récupère tous les utilisateurs ayant le rôle ROLE_GARANT
     *
     * @return Liste des utilisateurs garants
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r = it.vistafamiglia.vistafamilgia.user.entity.RoleName.ROLE_GARANT")
    List<User> findAllGuarantors();
}
