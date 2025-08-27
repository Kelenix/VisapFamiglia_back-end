package it.vistafamiglia.vistafamilgia.document.repository;

import it.vistafamiglia.vistafamilgia.document.entity.Document;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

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
 * <p>Cette interface est utilisée principalement par le {@link it.vistafamiglia.vistafamilgia.document.service.DocumentService}
 * pour accéder aux données des documents et effectuer des opérations de persistance.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 * @see User
 * @see it.vistafamiglia.vistafamilgia.document.service.DocumentService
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
}
