package it.vistafamiglia.dossier.repository;

import it.vistafamiglia.dossier.entity.ContactRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository pour la gestion des demandes de contact agent.
 */
@Repository
public interface ContactRequestRepository extends JpaRepository<ContactRequest, UUID> {

    /** Récupère toutes les demandes pour un dossier donné. */
    List<ContactRequest> findByDossier_Id(UUID dossierId);

    /** Récupère toutes les demandes d'un utilisateur donné. */
    List<ContactRequest> findByRequester_Id(UUID requesterId);

    /** Récupère toutes les demandes assignées à un agent donné. */
    List<ContactRequest> findByAssignedAgent_Id(UUID agentId);

    /** Récupère toutes les demandes assignées à un agent avec un statut donné. */
    List<ContactRequest> findByAssignedAgent_IdAndStatus(UUID agentId, String status);

    /** Compte les demandes par statut. */
    long countByStatus(String status);

    /** Récupère toutes les demandes triées par date de création décroissante. */
    List<ContactRequest> findAllByOrderByCreatedAtDesc();
}
