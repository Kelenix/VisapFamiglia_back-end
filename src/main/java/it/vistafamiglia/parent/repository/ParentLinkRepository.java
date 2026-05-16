package it.vistafamiglia.parent.repository;

import it.vistafamiglia.parent.service.ParentLinkService;
import it.vistafamiglia.parent.entity.ParentLink;
import it.vistafamiglia.parent.entity.VerificationStatus;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository pour l'accès aux données des liens de parenté dans le système VisApp Famiglia.
 *
 * <p>Cette interface étend {@link JpaRepository} pour fournir des opérations CRUD
 * standard sur l'entité {@link ParentLink}. Elle inclut également des méthodes
 * de recherche personnalisées spécifiques aux besoins métier de gestion des
 * relations familiales entre parents et enfants.</p>
 *
 * <p>Le repository utilise Spring Data JPA pour automatiser la génération des
 * requêtes SQL basées sur les noms de méthodes et les conventions de nommage.
 * Il fournit des méthodes optimisées pour la recherche et la gestion des liens
 * de parenté par utilisateur et par statut de vérification.</p>
 *
 * <p>Cette interface est utilisée principalement par le {@link ParentLinkService}
 * pour accéder aux données des liens de parenté et effectuer des opérations
 * de persistance. Elle supporte les fonctionnalités de gestion des relations
 * familiales et de vérification des liens.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see ParentLink
 * @see User
 * @see VerificationStatus
 * @see ParentLinkService
 */
@Repository
public interface ParentLinkRepository extends JpaRepository<ParentLink, UUID>{

    /**
     * Recherche tous les liens de parenté où l'utilisateur spécifié est le parent.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT pl FROM ParentLink pl WHERE pl.parent = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher tous les enfants liés à un parent spécifique</li>
     *   <li>Gérer le tableau de bord parental</li>
     *   <li>Vérifier les liens actifs et leur statut de vérification</li>
     *   <li>Supporter les fonctionnalités de suivi parental</li>
     *   <li>Faciliter la gestion des relations familiales multiples</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Tableau de bord parent affichant tous ses enfants liés</li>
     *   <li>Vérification de l'existence de liens actifs</li>
     *   <li>Gestion des permissions d'accès aux informations des enfants</li>
     *   <li>Support des fonctionnalités de reporting familial</li>
     * </ul></p>
     *
     * @param parent L'utilisateur parent pour lequel rechercher les liens
     * @return Liste de tous les liens de parenté où l'utilisateur est le parent
     */
    List<ParentLink> findByParent(User parent);

    /**
     * Recherche tous les liens de parenté où l'utilisateur spécifié est le parent
     * avec les relations parent et child chargées (fetch join).
     */
    @Query("SELECT pl FROM ParentLink pl LEFT JOIN FETCH pl.parent LEFT JOIN FETCH pl.child WHERE pl.parent = ?1")
    List<ParentLink> findByParentWithRelations(User parent);

    /**
     * Recherche tous les liens de parenté où l'utilisateur spécifié est le parent
     * et où le statut correspond au statut donné.
     *
     * @param parent L'utilisateur parent pour lequel rechercher les liens
     * @param status Le statut de vérification à filtrer
     * @return Liste des liens de parenté correspondant aux critères
     */
    List<ParentLink> findByParentAndStatus(User parent, VerificationStatus status);

    /**
     * Recherche tous les liens de parenté où l'utilisateur spécifié est le parent
     * et où le statut correspond au statut donné, avec les relations chargées (fetch join).
     *
     * @param parent L'utilisateur parent pour lequel rechercher les liens
     * @param status Le statut de vérification à filtrer
     * @return Liste des liens de parenté correspondant aux critères avec relations chargées
     */
    @Query("SELECT pl FROM ParentLink pl LEFT JOIN FETCH pl.parent LEFT JOIN FETCH pl.child WHERE pl.parent = ?1 AND pl.status = ?2")
    List<ParentLink> findByParentAndStatusWithRelations(User parent, VerificationStatus status);

    /**
     * Recherche tous les liens de parenté où l'utilisateur spécifié est l'enfant.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT pl FROM ParentLink pl WHERE pl.child = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher tous les parents liés à un enfant spécifique</li>
     *   <li>Gérer le tableau de bord de l'étudiant</li>
     *   <li>Vérifier les demandes de liaison en attente</li>
     *   <li>Supporter les fonctionnalités de gestion des relations familiales</li>
     *   <li>Faciliter la communication entre étudiants et parents</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Tableau de bord étudiant affichant ses parents liés</li>
     *   <li>Gestion des demandes de liaison en attente de vérification</li>
     *   <li>Vérification des liens actifs et vérifiés</li>
     *   <li>Support des fonctionnalités de partage d'informations</li>
     * </ul></p>
     *
     * @param child L'utilisateur enfant (étudiant) pour lequel rechercher les liens
     * @return Liste de tous les liens de parenté où l'utilisateur est l'enfant
     */
    List<ParentLink> findByChild(User child);

    /**
     * Compte le nombre total de liens de parenté pour un enfant spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(pl) FROM ParentLink pl WHERE pl.child = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Vérifier le nombre de parents liés à un enfant</li>
     *   <li>Valider les contraintes métier sur les relations familiales</li>
     *   <li>Supporter les fonctionnalités de reporting et de statistiques</li>
     *   <li>Gérer les limites de liens de parenté par enfant</li>
     *   <li>Faciliter la détection de liens multiples ou orphelins</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Validation qu'un enfant n'a pas trop de parents liés</li>
     *   <li>Détection d'enfants sans liens de parenté actifs</li>
     *   <li>Métriques sur la distribution des relations familiales</li>
     *   <li>Support des fonctionnalités de modération et d'audit</li>
     * </ul></p>
     *
     * @param child L'utilisateur enfant (étudiant) pour lequel compter les liens
     * @return Le nombre total de liens de parenté pour cet enfant
     */
    long countByChild(User child);

    /**
     * Vérifie l'existence d'un lien de parenté entre un parent et un enfant
     * avec un statut de vérification spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT EXISTS(SELECT 1 FROM ParentLink pl WHERE pl.parent = ?1 AND pl.child = ?2 AND pl.status = ?3)}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Vérifier l'existence de liens actifs entre un parent et un enfant</li>
     *   <li>Prévenir la création de liens en double</li>
     *   <li>Valider les contraintes métier sur les relations familiales</li>
     *   <li>Supporter les fonctionnalités de gestion des permissions</li>
     *   <li>Faciliter la détection de liens existants lors de la création</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Validation avant création d'un nouveau lien de parenté</li>
     *   <li>Vérification de l'existence de liens vérifiés actifs</li>
     *   <li>Détection de liens en attente de vérification</li>
     *   <li>Support des fonctionnalités de modération et de contrôle</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Cette méthode utilise une
     * requête EXISTS optimisée pour les vérifications d'existence, offrant
     * de meilleures performances que la récupération complète des entités.</p>
     *
     * @param parent L'utilisateur parent à vérifier
     * @param child L'utilisateur enfant (étudiant) à vérifier
     * @param status Le statut de vérification à vérifier
     * @return {@code true} si un lien existe avec les critères spécifiés, {@code false} sinon
     */
    boolean existsByParentAndChildAndStatus(User parent, User child, VerificationStatus status);

    /**
     * Récupère tous les liens de parenté avec les relations parent et child chargées (fetch join).
     * Cette méthode évite les problèmes de lazy loading.
     */
    @Query("SELECT pl FROM ParentLink pl LEFT JOIN FETCH pl.parent LEFT JOIN FETCH pl.child")
    List<ParentLink> findAllWithRelations();
    
    /**
     * Récupère un lien de parenté par ID avec les relations parent et child chargées (fetch join).
     * Cette méthode évite les problèmes de lazy loading.
     */
    @Query("SELECT DISTINCT pl FROM ParentLink pl LEFT JOIN FETCH pl.parent LEFT JOIN FETCH pl.child WHERE pl.id = :id")
    java.util.Optional<ParentLink> findByIdWithRelations(@org.springframework.data.repository.query.Param("id") UUID id);
}
