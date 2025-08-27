package it.vistafamiglia.vistafamilgia.guarent.repository;

import it.vistafamiglia.vistafamilgia.dossier.entity.VisaDossier;
import it.vistafamiglia.vistafamilgia.guarent.entity.GuarantAssignment;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository pour l'accès aux données des assignations de garant dans le système VisApp Famiglia.
 *
 * <p>Cette interface étend {@link JpaRepository} pour fournir des opérations CRUD
 * standard sur l'entité {@link GuarantAssignment}. Elle inclut également des méthodes
 * de recherche personnalisées spécifiques aux besoins métier de gestion des assignations
 * de garant et de suivi des engagements.</p>
 *
 * <p>Le repository utilise Spring Data JPA pour automatiser la génération des
 * requêtes SQL basées sur les noms de méthodes et les conventions de nommage.
 * Il fournit des méthodes optimisées pour la recherche et la gestion des assignations
 * par dossier, par garant et pour le comptage des engagements.</p>
 *
 * <p>Cette interface est utilisée principalement par le {@link it.vistafamiglia.vistafamilgia.guarent.service.GuarantAssignmentService}
 * pour accéder aux données des assignations de garant et effectuer des opérations
 * de persistance. Elle supporte les fonctionnalités de gestion des engagements
 * et de suivi des responsabilités des garants.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see GuarantAssignment
 * @see VisaDossier
 * @see User
 * @see it.vistafamiglia.vistafamilgia.guarent.service.GuarantAssignmentService
 */
@Repository
public interface GuarantAssignmentRepository extends JpaRepository<GuarantAssignment, UUID>{
    /**
     * Recherche toutes les assignations de garant pour un dossier de visa spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT ga FROM GuarantorAssignment ga WHERE ga.dossier = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher tous les garants assignés à un dossier spécifique</li>
     *   <li>Gérer les assignations multiples pour un même dossier</li>
     *   <li>Vérifier les engagements actifs et leur statut</li>
     *   <li>Supporter les fonctionnalités de suivi des garanties</li>
     *   <li>Faciliter la gestion des responsabilités partagées</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Vue d'ensemble des garants d'un dossier de visa</li>
     *   <li>Gestion des assignations multiples selon les exigences du pays</li>
     *   <li>Suivi des statuts d'engagement des différents garants</li>
     *   <li>Support des fonctionnalités de reporting et d'audit</li>
     * </ul></p>
     *
     * @param dossier Le dossier de visa pour lequel rechercher les assignations
     * @return Liste de toutes les assignations de garant pour ce dossier
     */
    List<GuarantAssignment> findByDossier(VisaDossier dossier);

    /**
     * Compte le nombre total d'assignations de garant pour un dossier spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(ga) FROM GuarantorAssignment ga WHERE ga.dossier = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Vérifier le nombre de garants assignés à un dossier</li>
     *   <li>Valider les contraintes métier sur les assignations</li>
     *   <li>Supporter les fonctionnalités de reporting et de statistiques</li>
     *   <li>Gérer les limites d'assignation par dossier</li>
     *   <li>Faciliter la détection de dossiers sans garant ou avec trop de garants</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Validation qu'un dossier a suffisamment de garants</li>
     *   <li>Détection de dossiers sans garant assigné</li>
     *   <li>Métriques sur la distribution des assignations</li>
     *   <li>Support des fonctionnalités de modération et de contrôle</li>
     * </ul></p>
     *
     * @param dossier Le dossier de visa pour lequel compter les assignations
     * @return Le nombre total d'assignations de garant pour ce dossier
     */
    long countByDossier(VisaDossier dossier);

    /**
     * Recherche toutes les assignations de garant pour un utilisateur garant spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT ga FROM GuarantorAssignment ga WHERE ga.guarantor = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher tous les dossiers pour lesquels un garant est responsable</li>
     *   <li>Gérer le tableau de bord du garant</li>
     *   <li>Vérifier les engagements actifs et leur statut</li>
     *   <li>Supporter les fonctionnalités de suivi des responsabilités</li>
     *   <li>Faciliter la gestion de la charge de travail du garant</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Tableau de bord garant affichant tous ses engagements</li>
     *   <li>Vérification de la charge de travail et des responsabilités</li>
     *   <li>Gestion des priorités selon l'urgence des dossiers</li>
     *   <li>Support des fonctionnalités de communication et de suivi</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Pour les garants avec un grand
     * nombre d'assignations, cette méthode pourrait bénéficier d'une pagination
     * ou d'un filtrage par statut d'assignation.</p>
     *
     * @param guarant L'utilisateur garant pour lequel rechercher les assignations
     * @return Liste de toutes les assignations de garant pour ce garant
     */
    List<GuarantAssignment> findByGuarant(User guarant);

}
