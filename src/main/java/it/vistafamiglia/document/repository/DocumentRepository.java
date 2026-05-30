package it.vistafamiglia.document.repository;

import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Repository pour l'accès aux données des documents dans le système VisApp Famiglia.
 *
 * <p>Cette interface étend {@link JpaRepository} pour fournir des opérations CRUD
 * standard sur l'entité {@link Document}. Elle inclut également des méthodes
 * de recherche personnalisées spécifiques aux besoins métier de gestion des documents.</p>
 *
 * <p>Le repository utilise Spring Data JPA pour automatiser la génération des
 * requêtes SQL basées sur les noms de méthodes et les conventions de nommage.
 * Il fournit des méthodes optimisées pour la recherche et le comptage des documents
 * par utilisateur.</p>
 *
 * <p>Cette interface est utilisée principalement par le {@link DocumentService}
 * pour accéder aux données des documents et effectuer des opérations de persistance.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 * @see User
 * @see DocumentService
 */
public interface DocumentRepository extends JpaRepository<Document, UUID>{

    /**
     * Recherche tous les documents uploadés par un utilisateur spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT d FROM Document d WHERE d.uploadedBy = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher l'historique des documents d'un utilisateur</li>
     *   <li>Gérer les quotas et limites de stockage par utilisateur</li>
     *   <li>Faciliter la recherche de documents spécifiques</li>
     *   <li>Supporter les fonctionnalités de tableau de bord utilisateur</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Pour les utilisateurs avec un grand
     * nombre de documents, cette méthode pourrait bénéficier d'une pagination
     * ou d'un filtrage par type de document.</p>
     *
     * @param uploadedBy L'utilisateur pour lequel rechercher les documents
     * @return Liste de tous les documents uploadés par l'utilisateur spécifié
     */
    List<Document> findByUploadedBy(User uploadedBy);

    /**
     * Compte le nombre total de documents uploadés par un utilisateur spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(d) FROM Document d WHERE d.uploadedBy = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Vérifier les limites de quota de documents par utilisateur</li>
     *   <li>Fournir des statistiques pour le tableau de bord</li>
     *   <li>Valider les contraintes métier sur le nombre de documents</li>
     *   <li>Supporter les fonctionnalités de monitoring et d'audit</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Cette méthode est optimisée
     * par la base de données et retourne directement le compteur sans
     * charger les entités complètes.</p>
     *
     * @param uploadedBy L'utilisateur pour lequel compter les documents
     * @return Le nombre total de documents uploadés par l'utilisateur spécifié
     */
    long countByUploadedBy(User uploadedBy);

    /**
     * Recherche tous les documents associés à un dossier de visa spécifique.
     *
     * <p>Cette méthode utilise une requête native pour récupérer les documents
     * via la table d'assignation document_assignments. Elle est utilisée pour
     * la suppression en cascade des documents lors de la suppression d'un dossier.</p>
     *
     * @param dossierId L'identifiant du dossier de visa
     * @return Liste de tous les documents associés au dossier spécifié
     */
    @Query(value = "SELECT d.* FROM documents d " +
                   "INNER JOIN document_assignments da ON d.id = da.document_id " +
                   "WHERE da.dossier_id = :dossierId", nativeQuery = true)
    List<Document> findByDossierId(@Param("dossierId") UUID dossierId);

    /**
     * Recherche tous les documents associés à un dossier de visa.
     *
     * @param dossier Le dossier de visa
     * @return Liste de tous les documents associés au dossier
     */
    @Query(value = "SELECT d.* FROM documents d " +
                   "INNER JOIN document_assignments da ON d.id = da.document_id " +
                   "WHERE da.dossier_id = :dossierId", nativeQuery = true)
    List<Document> findByDossier(@Param("dossierId") it.vistafamiglia.dossier.entity.VisaDossier dossier);

    /**
     * Supprime tous les documents associés à un dossier de visa.
     *
     * @param dossier Le dossier de visa
     */
    @Modifying
    @Query(value = "DELETE FROM documents WHERE id IN (" +
                   "SELECT da.document_id FROM document_assignments da " +
                   "WHERE da.dossier_id = :dossierId)", nativeQuery = true)
    void deleteByDossier(@Param("dossierId") it.vistafamiglia.dossier.entity.VisaDossier dossier);

    /**
     * Supprime tous les documents associés à un dossier de visa par ID.
     *
     * @param dossierId L'ID du dossier de visa
     */
    @Modifying
    @Query(value = "DELETE FROM documents WHERE id IN (" +
                   "SELECT da.document_id FROM document_assignments da " +
                   "WHERE da.dossier_id = :dossierId)", nativeQuery = true)
    void deleteByDossierId(@Param("dossierId") UUID dossierId);

    /**
     * Récupère tous les documents appartenant à un ensemble de dossiers et ayant un statut donné.
     * Utilisé par l'agent pour lister les documents en attente (UPLOADED) ou en révision (IN_REVIEW).
     *
     * @param dossierIds Liste des IDs de dossiers accessibles par l'agent
     * @param status     Nom du statut de vérification (ex: "UPLOADED", "IN_REVIEW")
     * @return Liste des documents correspondants
     */
    @Query(value = "SELECT d.* FROM documents d " +
                   "INNER JOIN document_assignments da ON d.id = da.document_id " +
                   "WHERE da.dossier_id IN (:dossierIds) AND d.status = :status",
           nativeQuery = true)
    List<Document> findByDossierIdsAndStatus(@Param("dossierIds") List<UUID> dossierIds,
                                              @Param("status") String status);
}
