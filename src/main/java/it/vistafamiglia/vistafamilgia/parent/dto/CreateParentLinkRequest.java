package it.vistafamiglia.vistafamilgia.parent.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

/**
 * DTO de requête pour la création d'un nouveau lien de parenté dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les données nécessaires pour créer un nouveau lien
 * de parenté entre un utilisateur parent et un utilisateur enfant (étudiant).
 * Elle utilise des annotations de validation Jakarta pour garantir l'intégrité
 * des données avant traitement.</p>
 *
 * <p>La création d'un lien de parenté est le point de départ du processus
 * de vérification des relations familiales. Une fois créé, le lien est
 * initialement en statut PENDING et doit être vérifié par un agent ou
 * administrateur avant d'être activé.</p>
 *
 * <p>Cette classe est utilisée dans le processus de workflow de création
 * des liens familiaux, permettant aux parents de demander l'accès aux
 * informations de leurs enfants de manière sécurisée et contrôlée.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see it.vistafamiglia.vistafamilgia.parent.entity
 * @see it.vistafamiglia.vistafamilgia.parent.service.ParentLinkService#create
 */
@Data
public class CreateParentLinkRequest {

    /**
     * Identifiant unique de l'utilisateur enfant (étudiant) à lier.
     *
     * <p>Ce champ spécifie l'utilisateur étudiant avec lequel le parent
     * souhaite établir une relation familiale. L'identifiant doit correspondre
     * à un utilisateur existant dans le système ayant le rôle ETUDIANT.</p>
     *
     * <p>L'importance de ce champ dans le processus inclut :
     * <ul>
     *   <li><strong>Identification de l'enfant :</strong> Détermine l'étudiant cible de la liaison</li>
     *   <li><strong>Validation de l'existence :</strong> Vérification que l'utilisateur existe</li>
     *   <li><strong>Contrôle des rôles :</strong> Confirmation que l'utilisateur est un étudiant</li>
     *   <li><strong>Éviter les doublons :</strong> Prévention des liens multiples avec le même enfant</li>
     *   <li><strong>Traçabilité :</strong> Association claire entre parent et enfant</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotNull} garantit qu'un identifiant valide
     * est fourni, évitant la création de liens orphelins ou invalides.</p>
     *
     * <p><strong>Processus de validation :</strong>
     * <ul>
     *   <li>Vérification de l'existence de l'utilisateur dans le système</li>
     *   <li>Confirmation que l'utilisateur a le rôle ETUDIANT</li>
     *   <li>Vérification qu'aucun lien actif n'existe déjà</li>
     *   <li>Validation des permissions du parent demandeur</li>
     * </ul></p>
     *
     * <p><strong>Note de sécurité :</strong> Ce champ ne doit contenir que
     * l'identifiant de l'enfant, et non des informations personnelles
     * sensibles qui pourraient être exposées dans les logs ou l'API.</p>
     */
    @NotNull
    private UUID childUserId;
}
