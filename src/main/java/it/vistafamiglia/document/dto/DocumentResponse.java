package it.vistafamiglia.document.dto;

import it.vistafamiglia.document.entity.Document;
import java.util.UUID;


/**
 * DTO (Data Transfer Object) pour la réponse des informations de document.
 *
 * <p>Cette classe record représente les informations essentielles d'un document
 * transmises aux clients de l'API. Elle encapsule les métadonnées publiques
 * du document sans exposer les informations sensibles comme les chemins de
 * stockage internes ou les hashes cryptographiques.</p>
 *
 * <p>Le record est immutable par défaut, garantissant la sécurité des données
 * lors de la transmission entre composants. Il inclut uniquement les informations
 * nécessaires pour l'affichage et la gestion des documents côté client.</p>
 *
 * <p>Cette classe est utilisée principalement pour :
 * <ul>
 *   <li>Les réponses d'upload de documents</li>
 *   <li>Les listes de documents dans les dossiers</li>
 *   <li>Les confirmations de vérification</li>
 *   <li>La sérialisation JSON pour les réponses API</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 */
public record DocumentResponse(
        /** Identifiant unique du document */
        UUID id,

        /** Type de document selon la classification métier */
        String type,
        /** Type MIME du fichier (ex: "application/pdf", "image/jpeg") */
        String contentType,

        /** Taille du fichier en octets */
        long sizeBytes,

        /** Nom original du fichier uploadé */
        String originalFilename,

        /** Statut de vérification du document */
        String verificationStatus,

        /** Date et heure de l'upload du document */
        java.time.Instant createdAt
) {
}
