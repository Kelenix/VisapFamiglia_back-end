package it.vistafamiglia.dossier.dto;

import it.vistafamiglia.dossier.entity.VisaDossier;
import java.util.UUID;


/**
 * DTO (Data Transfer Object) pour la réponse des informations de dossier de visa.
 *
 * <p>Cette classe record représente les informations essentielles d'un dossier
 * de visa transmises aux clients de l'API. Elle encapsule les métadonnées
 * publiques du dossier sans exposer les informations sensibles ou internes.</p>
 *
 * <p>Le record est immutable par défaut, garantissant la sécurité des données
 * lors de la transmission entre composants. Il inclut uniquement les informations
 * nécessaires pour l'affichage et la gestion des dossiers côté client.</p>
 *
 * <p>Cette classe est utilisée principalement pour :
 * <ul>
 *   <li>Les réponses de création de dossier</li>
 *   <li>Les réponses de récupération de dossier</li>
 *   <li>Les listes de dossiers dans les tableaux de bord</li>
 *   <li>La sérialisation JSON pour les réponses API</li>
 * </ul></p>
 *
 * <p>Les informations sensibles comme les détails de l'agent assigné, les
 * timestamps internes ou les options premium ne sont pas exposées via
 * cette réponse pour des raisons de sécurité et de confidentialité.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 */
public record DossierResponse(
        /** Identifiant unique du dossier de visa */
        UUID id,

        /** Numéro unique du dossier de visa */
        String dossierNumber,

        /** Pays de destination pour le visa demandé */
        String visaCountry,

        /** Statut actuel du dossier (DRAFT, SUBMITTED, IN_REVIEW, APPROVED, REJECTED) */
        String status,

        /** Date de création du dossier */
        java.time.Instant createdAt,

        /** Date de soumission du dossier (null si pas encore soumis) */
        java.time.Instant submittedAt,

        /** Raison du rejet du dossier (null si pas rejeté) */
        String rejectionReason,

        /** Informations du propriétaire du dossier */
        OwnerInfo owner,

        /** Indique si le dossier est complet (tous les documents requis présents) */
        Boolean isComplete,

        /** Nombre de documents manquants */
        Integer missingDocumentsCount,

        /** Liste des types de documents manquants */
        java.util.List<String> missingDocuments
) {
    /**
     * Informations du propriétaire du dossier
     */
    public record OwnerInfo(
            /** Identifiant de l'utilisateur */
            UUID id,
            
            /** Email de l'utilisateur */
            String email,
            
            /** Prénom de l'utilisateur */
            String firstName,
            
            /** Nom de famille de l'utilisateur */
            String lastName
    ) {}
}
