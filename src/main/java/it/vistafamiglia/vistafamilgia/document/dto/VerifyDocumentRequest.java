package it.vistafamiglia.vistafamilgia.document.dto;

import it.vistafamiglia.vistafamilgia.document.entity.DocVerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO de requête pour la vérification d'un document.
 *
 * <p>Cette classe encapsule les données nécessaires pour qu'un administrateur
 * ou un agent VisApp puisse vérifier ou rejeter un document soumis par un utilisateur.
 * Elle inclut le nouveau statut de vérification et une raison optionnelle pour
 * le rejet.</p>
 *
 * <p>La classe utilise des annotations de validation Jakarta pour garantir
 * l'intégrité des données avant traitement. Le statut de vérification est
 * obligatoire et doit être soit VERIFIED soit REJECTED.</p>
 *
 * <p>Cette classe est utilisée dans le processus de workflow de vérification
 * des documents, permettant aux agents de prendre des décisions éclairées
 * et de fournir un feedback approprié aux utilisateurs.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see DocVerificationStatus
 * @see it.vistafamiglia.vistafamilgia.document.service.DocumentService#verify
 */

@Data
public class VerifyDocumentRequest {

    /**
     * Nouveau statut de vérification du document.
     *
     * <p>Ce champ définit le nouveau statut à assigner au document.
     * Seules deux valeurs sont autorisées :
     * <ul>
     *   <li><strong>VERIFIED :</strong> Le document est approuvé et validé</li>
     *   <li><strong>REJECTED :</strong> Le document est rejeté et nécessite des corrections</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotNull} garantit que cette valeur est toujours fournie.
     * Le service de vérification valide que seules ces deux valeurs sont acceptées.</p>
     *
     * <p><strong>Note métier :</strong> Les statuts UPLOADED et IN_REVIEW ne peuvent
     * pas être assignés via cette requête car ils représentent des états transitoires
     * du workflow de vérification.</p>
     */
    @NotNull
    private DocVerificationStatus status; // VERIFIED or REJECTED

    /**
     * Raison du rejet du document (optionnel).
     *
     * <p>Ce champ contient une explication détaillée des raisons du rejet
     * d'un document. Il est principalement utilisé quand le statut est REJECTED
     * pour fournir un feedback constructif à l'utilisateur.</p>
     *
     * <p>Les raisons typiques de rejet peuvent inclure :
     * <ul>
     *   <li>Format de fichier non supporté</li>
     *   <li>Qualité d'image insuffisante</li>
     *   <li>Document expiré ou obsolète</li>
     *   <li>Informations manquantes ou illisibles</li>
     *   <li>Document non conforme aux exigences</li>
     * </ul></p>
     *
     * <p>Ce champ est optionnel et peut être {@code null} si aucune raison
     * spécifique n'est nécessaire (ex: lors d'une vérification positive).</p>
     */
    private String reason;
}
