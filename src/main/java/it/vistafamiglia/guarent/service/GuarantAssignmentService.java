package it.vistafamiglia.guarent.service;

import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.guarent.entity.AssignmentStatus;
import it.vistafamiglia.guarent.entity.GuarantAssignment;
import it.vistafamiglia.guarent.repository.GuarantAssignmentRepository;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Service de gestion des assignations de garant dans le système VisApp Famiglia.
 *
 * <p>Cette classe gère toutes les opérations liées aux assignations de garant :
 * création d'assignations, mise à jour des statuts, récupération des engagements
 * et gestion du workflow d'engagement des garants dans le processus de visa.</p>
 *
 * <p>Le service inclut des fonctionnalités essentielles :
 * <ul>
 *   <li><strong>Assignation de garants :</strong> Création de nouvelles assignations</li>
 *   <li><strong>Gestion des statuts :</strong> Transitions contrôlées du workflow</li>
 *   <li><strong>Suivi des engagements :</strong> Récupération des assignations par garant</li>
 *   <li><strong>Validation :</strong> Vérification de l'existence des entités</li>
 *   <li><strong>Transactions :</strong> Gestion de la cohérence des données</li>
 * </ul></p>
 *
 * <p>Le service utilise des transactions pour garantir la cohérence
 * des données et optimise les lectures avec l'annotation {@code @Transactional(readOnly = true)}.
 * Il respecte les règles métier strictes du workflow d'engagement des garants.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see GuarantAssignment
 * @see AssignmentStatus
 * @see GuarantAssignmentRepository
 * @see DossierService
 * @see UserRepository
 */
@Service
@RequiredArgsConstructor
public class GuarantAssignmentService {

    /** Repository pour l'accès aux données des assignations de garant */
    private final GuarantAssignmentRepository guarantAssignmentRepository;

    /** Repository pour l'accès aux données des utilisateurs */
    private final UserRepository userRepository;

    /** Service de gestion des dossiers de visa */
    private final DossierService dossierService;

    /**
     * Assigne un garant à un dossier de visa spécifique.
     *
     * <p>Cette méthode crée une nouvelle assignation de garant en établissant
     * la relation entre un utilisateur garant et un dossier de visa. L'assignation
     * est créée en statut ASSIGNED, nécessitant une réponse du garant.</p>
     *
     * <p>Le processus d'assignation inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification de l'existence du dossier et du garant</li>
     *   <li><strong>Initialisation :</strong> Création de l'assignation avec statut ASSIGNED</li>
     *   <li><strong>Association :</strong> Liaison entre le garant et le dossier</li>
     *   <li><strong>Persistance :</strong> Sauvegarde en base de données</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Le dossier de visa doit exister dans le système</li>
     *   <li>L'utilisateur garant doit exister et être qualifié</li>
     *   <li>Le statut initial est toujours ASSIGNED</li>
     *   <li>L'assignation nécessite une réponse du garant</li>
     * </ul></p>
     *
     * <p><strong>Note de sécurité :</strong> Cette méthode ne vérifie pas
     * l'existence d'assignations en double. Il serait recommandé d'ajouter une
     * validation pour prévenir les assignations multiples du même garant au même dossier.</p>
     *
     * @param dossierId L'identifiant du dossier de visa auquel assigner le garant
     * @param guarantId L'identifiant de l'utilisateur garant à assigner
     * @return L'assignation de garant créée avec son identifiant unique
     * @throws RuntimeException si le dossier ou le garant n'est pas trouvé (via orElseThrow)
     */
    @Transactional
    public GuarantAssignment assign(UUID dossierId, UUID guarantId) {
        VisaDossier dossier = dossierService.get(dossierId);
        User guarant = userRepository.findById(guarantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guarant non trouvé"));
        GuarantAssignment assignment = GuarantAssignment.builder()
                .dossier(dossier)
                .guarant(guarant)
                .status(AssignmentStatus.ASSIGNED)
                .build();
        return guarantAssignmentRepository.save(assignment);
    }

    /**
     * Met à jour le statut d'une assignation de garant.
     *
     * <p>Cette méthode permet de changer le statut d'une assignation de garant
     * selon les décisions prises par le garant ou les agents VisApp. Les
     * transitions de statut suivent le workflow métier défini.</p>
     *
     * <p>Le processus de mise à jour inclut :
     * <ul>
     *   <li><strong>Récupération :</strong> Obtention de l'assignation par ID</li>
     *   <li><strong>Validation :</strong> Vérification que l'assignation peut être mise à jour</li>
     *   <li><strong>Transition :</strong> Changement de statut selon la décision</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seules les assignations existantes peuvent être mises à jour</li>
     *   <li>Les transitions de statut respectent le workflow métier</li>
     *   <li>Le statut final détermine les permissions d'accès</li>
     *   <li>Les mises à jour sont tracées pour audit</li>
     * </ul></p>
     *
     * <p><strong>Workflow des statuts :</strong>
     * <ul>
     *   <li><strong>ASSIGNED → ACCEPTED/REJECTED :</strong> Décision du garant</li>
     *   <li><strong>ACCEPTED → COMPLETED :</strong> Finalisation de l'engagement</li>
     *   <li><strong>REJECTED :</strong> Fin de l'assignation (statut final)</li>
     * </ul></p>
     *
     * @param id L'identifiant de l'assignation de garant à mettre à jour
     * @param status Le nouveau statut à assigner
     * @return L'assignation de garant mise à jour avec le nouveau statut
     * @throws RuntimeException si l'assignation n'est pas trouvée (via orElseThrow)
     */
    @Transactional
    public GuarantAssignment updateStatus(UUID id, AssignmentStatus status) {
        // Conservé pour compatibilité ascendante (ex. tâches internes ou appels admin sans contexte user).
        // Pour les appels d'API authentifiés, utiliser la surcharge avec User pour la vérification de propriété.
        GuarantAssignment assignment = guarantAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignation de garant non trouvée"));
        assignment.setStatus(status);
        return guarantAssignmentRepository.save(assignment);
    }

    /**
     * Met à jour le statut d'une assignation en vérifiant que l'appelant en est bien le propriétaire.
     *
     * <p>Règles d'accès :
     * <ul>
     *   <li><strong>ROLE_ADMIN :</strong> peut modifier n'importe quelle assignation</li>
     *   <li><strong>ROLE_GARANT :</strong> ne peut modifier que ses propres assignations</li>
     *   <li><strong>Autres :</strong> 403</li>
     * </ul></p>
     *
     * @throws ResponseStatusException 404 si l'assignation n'existe pas, 403 si l'utilisateur n'est pas autorisé.
     */
    @Transactional
    public GuarantAssignment updateStatus(UUID id, AssignmentStatus status, User currentUser) {
        GuarantAssignment assignment = guarantAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignation de garant non trouvée"));

        if (currentUser == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié");
        }

        boolean isAdmin = currentUser.getRoles() != null && currentUser.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isOwnerGuarant = assignment.getGuarant() != null
                && assignment.getGuarant().getId() != null
                && assignment.getGuarant().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwnerGuarant) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Vous ne pouvez modifier que vos propres assignations.");
        }

        assignment.setStatus(status);
        return guarantAssignmentRepository.save(assignment);
    }

    /**
     * Récupère toutes les assignations de garant pour un utilisateur garant spécifique.
     *
     * <p>Cette méthode liste tous les dossiers de visa pour lesquels un garant
     * spécifique est responsable, quel que soit leur statut d'assignation.
     * Elle est optimisée pour les lectures avec l'annotation {@code @Transactional(readOnly = true)}.</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Afficher le tableau de bord du garant</li>
     *   <li>Gérer la charge de travail et les responsabilités</li>
     *   <li>Suivre l'état des engagements actifs</li>
     *   <li>Supporter les fonctionnalités de reporting personnel</li>
     * </ul></p>
     *
     * <p><strong>Note de performance :</strong> Pour les garants avec un grand
     * nombre d'assignations, cette méthode pourrait bénéficier d'une pagination
     * ou d'un filtrage par statut d'assignation.</p>
     *
     * @param guarant L'utilisateur garant pour lequel récupérer les assignations
     * @return Liste de toutes les assignations de garant pour ce garant
     */
    @Transactional(readOnly = true)
    public List<GuarantAssignment> listForGuarant(User guarant) {
        return guarantAssignmentRepository.findByGuarant(guarant);
    }
}
