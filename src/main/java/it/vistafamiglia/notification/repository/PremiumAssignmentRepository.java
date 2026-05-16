package it.vistafamiglia.notification.repository;

import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour la gestion des assignations premium en base de données
 *
 * Cette interface étend JpaRepository pour fournir les opérations CRUD
 * de base sur l'entité PremiumAssignment. Elle inclut également des méthodes
 * personnalisées pour des requêtes spécifiques au domaine métier.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Repository
public interface PremiumAssignmentRepository extends JpaRepository<PremiumAssignment, UUID> {

    /**
     * Récupère l'assignation active d'un étudiant
     *
     * @param student L'étudiant
     * @return L'assignation active de l'étudiant (s'il en existe une)
     */
    @Query("SELECT pa FROM PremiumAssignment pa WHERE pa.student = :student AND pa.status = 'ACTIVE'")
    Optional<PremiumAssignment> findActiveByStudent(@Param("student") User student);

    /**
     * Récupère toutes les assignations d'un agent
     *
     * @param agent L'agent
     * @return Liste des assignations de l'agent
     */
    @Query("SELECT pa FROM PremiumAssignment pa WHERE pa.agent = :agent ORDER BY pa.createdAt DESC")
    List<PremiumAssignment> findByAgent(@Param("agent") User agent);

    /**
     * Récupère les assignations actives d'un agent
     *
     * @param agent L'agent
     * @return Liste des assignations actives de l'agent
     */
    @Query("SELECT pa FROM PremiumAssignment pa WHERE pa.agent = :agent AND pa.status = 'ACTIVE' ORDER BY pa.createdAt DESC")
    List<PremiumAssignment> findActiveByAgent(@Param("agent") User agent);

    /**
     * Vérifie si un étudiant a déjà une assignation active
     *
     * @param student L'étudiant
     * @return true si l'étudiant a une assignation active, false sinon
     */
    @Query("SELECT COUNT(pa) > 0 FROM PremiumAssignment pa WHERE pa.student = :student AND pa.status = 'ACTIVE'")
    boolean existsActiveByStudent(@Param("student") User student);

    /**
     * Récupère toutes les assignations actives
     *
     * @return Liste de toutes les assignations actives
     */
    @Query("SELECT pa FROM PremiumAssignment pa WHERE pa.status = 'ACTIVE' ORDER BY pa.createdAt DESC")
    List<PremiumAssignment> findAllActive();
    
    /**
     * Récupère toutes les assignations actives avec les relations student et agent chargées
     *
     * @return Liste de toutes les assignations actives avec relations chargées
     */
    @Query("SELECT DISTINCT pa FROM PremiumAssignment pa LEFT JOIN FETCH pa.student LEFT JOIN FETCH pa.agent WHERE pa.status = 'ACTIVE' ORDER BY pa.createdAt DESC")
    List<PremiumAssignment> findAllActiveWithRelations();
    
    /**
     * Récupère une assignation par ID avec les relations student et agent chargées
     *
     * @param id L'ID de l'assignation
     * @return L'assignation avec relations chargées
     */
    @Query("SELECT pa FROM PremiumAssignment pa LEFT JOIN FETCH pa.student LEFT JOIN FETCH pa.agent WHERE pa.id = :id")
    java.util.Optional<PremiumAssignment> findByIdWithRelations(@Param("id") java.util.UUID id);

    /**
     * Compte le nombre d'assignations actives d'un agent
     *
     * @param agent L'agent
     * @return Nombre d'assignations actives de l'agent
     */
    @Query("SELECT COUNT(pa) FROM PremiumAssignment pa WHERE pa.agent = :agent AND pa.status = 'ACTIVE'")
    long countActiveByAgent(@Param("agent") User agent);

    /**
     * Récupère l'historique des assignations d'un étudiant
     *
     * @param student L'étudiant
     * @return Liste de toutes les assignations de l'étudiant (actives et inactives)
     */
    @Query("SELECT pa FROM PremiumAssignment pa WHERE pa.student = :student ORDER BY pa.createdAt DESC")
    List<PremiumAssignment> findHistoryByStudent(@Param("student") User student);
}
