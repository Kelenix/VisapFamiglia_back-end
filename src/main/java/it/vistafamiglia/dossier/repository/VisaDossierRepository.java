package it.vistafamiglia.dossier.repository;

import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour l'accès aux données des dossiers de visa dans le système VisApp Famiglia.
 *
 * <p>Cette interface étend {@link JpaRepository} pour fournir des opérations CRUD
 * standard sur l'entité {@link VisaDossier}. Elle inclut également des méthodes
 * de recherche personnalisées spécifiques aux besoins métier de gestion des dossiers.</p>
 *
 * <p>Le repository utilise Spring Data JPA pour automatiser la génération des
 * requêtes SQL basées sur les noms de méthodes et les conventions de nommage.
 * Il fournit des méthodes optimisées pour la recherche et la gestion des dossiers
 * par propriétaire.</p>
 *
 * <p>Cette interface est utilisée principalement par le {@link DossierService}
 * pour accéder aux données des dossiers et effectuer des opérations de persistance.
 * Elle peut être étendue à l'avenir pour inclure des requêtes plus complexes
 * selon les besoins métier évolutifs.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see User
 * @see DossierService
 */
public interface VisaDossierRepository extends JpaRepository<VisaDossier, UUID>{
    /**
     * Recherche tous les dossiers de visa appartenant à un utilisateur spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT vd FROM VisaDossier vd WHERE vd.owner = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher l'historique des dossiers d'un utilisateur</li>
     *   <li>Gérer les tableaux de bord utilisateur</li>
     *   <li>Vérifier les dossiers actifs et leur statut</li>
     *   <li>Supporter les fonctionnalités de suivi et de gestion</li>
     *   <li>Faciliter la recherche de dossiers spécifiques</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Pour les utilisateurs avec un grand
     * nombre de dossiers, cette méthode pourrait bénéficier d'une pagination
     * ou d'un filtrage par statut. Des requêtes personnalisées pourraient
     * également être ajoutées pour optimiser les cas d'usage spécifiques.</p>
     *
     * <p><strong>Cas d'usage typiques :</strong>
     * <ul>
     *   <li>Tableau de bord utilisateur affichant tous ses dossiers</li>
     *   <li>Vérification de l'existence de dossiers actifs</li>
     *   <li>Gestion des priorités et des workflows</li>
     *   <li>Support des fonctionnalités de reporting et d'audit</li>
     * </ul></p>
     *
     * @param owner L'utilisateur propriétaire des dossiers à rechercher
     * @return Liste de tous les dossiers de visa appartenant à l'utilisateur spécifié
     */
    List<VisaDossier> findByOwner(User owner);

    Optional<VisaDossier> findTopByOrderByDossierNumberDesc();

    /**
     * Recherche tous les dossiers de visa avec un statut spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT vd FROM VisaDossier vd WHERE vd.dossierStatus = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Filtrer les dossiers par statut pour les administrateurs</li>
     *   <li>Afficher les dossiers en attente de traitement</li>
     *   <li>Gérer les workflows de traitement des dossiers</li>
     *   <li>Fournir des statistiques par statut</li>
     *   <li>Supporter les fonctionnalités de reporting</li>
     * </ul></p>
     *
     * @param dossierStatus Le statut des dossiers à rechercher
     * @return Liste de tous les dossiers avec le statut spécifié
     */
    List<VisaDossier> findByDossierStatus(DossierStatus dossierStatus);

    /**
     * Recherche tous les dossiers de visa avec un ou plusieurs statuts.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT vd FROM VisaDossier vd WHERE vd.dossierStatus IN ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Récupérer les dossiers traités (APPROVED et REJECTED)</li>
     *   <li>Filtrer les dossiers par plusieurs statuts simultanément</li>
     *   <li>Gérer les workflows complexes de traitement</li>
     *   <li>Fournir des statistiques par groupe de statuts</li>
     *   <li>Supporter les fonctionnalités de reporting avancées</li>
     * </ul></p>
     *
     * @param dossierStatuses La liste des statuts des dossiers à rechercher
     * @return Liste de tous les dossiers avec les statuts spécifiés
     */
    List<VisaDossier> findByDossierStatusIn(List<DossierStatus> dossierStatuses);

    /**
     * Compte le nombre de dossiers avec un statut spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(vd) FROM VisaDossier vd WHERE vd.dossierStatus = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Générer des statistiques par statut</li>
     *   <li>Calculer les taux d'approbation et de rejet</li>
     *   <li>Fournir des métriques pour les tableaux de bord</li>
     *   <li>Supporter les fonctionnalités de reporting</li>
     *   <li>Optimiser les performances des requêtes de comptage</li>
     * </ul></p>
     *
     * @param dossierStatus Le statut des dossiers à compter
     * @return Nombre de dossiers avec le statut spécifié
     */
    long countByDossierStatus(DossierStatus dossierStatus);

    /**
     * Recherche tous les dossiers assignés à un agent spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT vd FROM VisaDossier vd WHERE vd.assignedAgent = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher les dossiers assignés à un agent dans son dashboard</li>
     *   <li>Limiter la visibilité des dossiers aux agents assignés</li>
     *   <li>Gérer la charge de travail de chaque agent</li>
     *   <li>Fournir des statistiques par agent</li>
     *   <li>Supporter les fonctionnalités de suivi et de gestion</li>
     * </ul></p>
     *
     * @param assignedAgent L'agent assigné aux dossiers à rechercher
     * @return Liste de tous les dossiers assignés à l'agent spécifié
     */
    List<VisaDossier> findByAssignedAgent(User assignedAgent);

    /**
     * Recherche tous les dossiers assignés à un agent avec un statut spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT vd FROM VisaDossier vd WHERE vd.assignedAgent = ?1 AND vd.dossierStatus = ?2}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Filtrer les dossiers d'un agent par statut</li>
     *   <li>Afficher les dossiers en attente de traitement par un agent</li>
     *   <li>Gérer les workflows de traitement des dossiers par agent</li>
     *   <li>Fournir des statistiques par agent et statut</li>
     *   <li>Supporter les fonctionnalités de reporting par agent</li>
     * </ul></p>
     *
     * @param assignedAgent L'agent assigné aux dossiers à rechercher
     * @param dossierStatus Le statut des dossiers à rechercher
     * @return Liste des dossiers assignés à l'agent avec le statut spécifié
     */
    List<VisaDossier> findByAssignedAgentAndDossierStatus(User assignedAgent, DossierStatus dossierStatus);

    /**
     * Compte le nombre de dossiers assignés à un agent avec un statut spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(vd) FROM VisaDossier vd WHERE vd.assignedAgent = ?1 AND vd.dossierStatus = ?2}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Générer des statistiques par agent et statut</li>
     *   <li>Calculer la charge de travail de chaque agent</li>
     *   <li>Fournir des métriques pour les tableaux de bord agents</li>
     *   <li>Supporter les fonctionnalités de reporting par agent</li>
     *   <li>Optimiser les performances des requêtes de comptage par agent</li>
     * </ul></p>
     *
     * @param assignedAgent L'agent assigné aux dossiers à compter
     * @param dossierStatus Le statut des dossiers à compter
     * @return Nombre de dossiers assignés à l'agent avec le statut spécifié
     */
    long countByAssignedAgentAndDossierStatus(User assignedAgent, DossierStatus dossierStatus);

    /**
     * Recherche les dossiers non assignés avec un statut spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT vd FROM VisaDossier vd WHERE vd.assignedAgent IS NULL AND vd.dossierStatus = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher les dossiers disponibles pour assignation</li>
     *   <li>Permettre aux agents de s'auto-assigner des dossiers</li>
     *   <li>Gérer la file d'attente des dossiers non traités</li>
     *   <li>Fournir des statistiques sur les dossiers en attente</li>
     *   <li>Supporter les fonctionnalités d'auto-assignation</li>
     * </ul></p>
     *
     * @param dossierStatus Le statut des dossiers à rechercher
     * @return Liste des dossiers non assignés avec le statut spécifié
     */
    List<VisaDossier> findByAssignedAgentIsNullAndDossierStatus(DossierStatus dossierStatus);

    /**
     * Compte le nombre de dossiers assignés à un agent.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT COUNT(vd) FROM VisaDossier vd WHERE vd.assignedAgent = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Calculer la charge de travail totale d'un agent</li>
     *   <li>Fournir des statistiques globales par agent</li>
     *   <li>Gérer les métriques de performance</li>
     *   <li>Supporter les fonctionnalités de reporting</li>
     *   <li>Optimiser les performances des requêtes de comptage</li>
     * </ul></p>
     *
     * @param assignedAgent L'agent assigné aux dossiers à compter
     * @return Nombre total de dossiers assignés à l'agent
     */
    long countByAssignedAgent(User assignedAgent);

    // FM-07 — Archivage
    List<VisaDossier> findByArchivedFalseOrderByCreatedAtDesc();
    List<VisaDossier> findByArchivedTrueOrderByArchivedAtDesc();
    long countByArchivedTrue();

    @Query("SELECT v FROM VisaDossier v WHERE v.archived = false AND v.dossierStatus IN :statuses AND v.updatedAt < :before")
    List<VisaDossier> findEligibleForArchiving(@Param("statuses") List<DossierStatus> statuses, @Param("before") java.time.Instant before);

    // FM-02 — Statistiques
    @Query(value = "SELECT visa_country, COUNT(*) as cnt FROM visa_dossiers WHERE archived = false GROUP BY visa_country ORDER BY cnt DESC LIMIT 10", nativeQuery = true)
    List<Object[]> countByCountryNative();

    @Query(value = "SELECT TO_CHAR(created_at, 'YYYY-MM') as month, COUNT(*) as cnt FROM visa_dossiers WHERE created_at >= :since GROUP BY TO_CHAR(created_at, 'YYYY-MM') ORDER BY month ASC", nativeQuery = true)
    List<Object[]> countByMonthNative(@Param("since") java.time.Instant since);
}
