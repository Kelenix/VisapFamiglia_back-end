package it.vistafamiglia.vistafamilgia.dossier.entity;

/**
 * Énumération des statuts possibles d'un dossier de visa dans le système VisApp Famiglia.
 *
 * <p>Cette énumération définit les états successifs d'un dossier de visa tout au long
 * de son cycle de vie, depuis sa création jusqu'à sa finalisation. Chaque statut
 * représente une étape spécifique du processus de traitement des demandes de visa.</p>
 *
 * <p>Les statuts suivent un workflow logique qui reflète le processus métier :
 * <ul>
 *   <li>Création et préparation du dossier</li>
 *   <li>Soumission pour traitement</li>
 *   <li>Examen par les agents VisApp</li>
 *   <li>Décision finale (approbation ou rejet)</li>
 * </ul></p>
 *
 * <p>Cette énumération est utilisée pour :
 * <ul>
 *   <li>Suivre l'état de progression des dossiers</li>
 *   <li>Déclencher des notifications appropriées aux utilisateurs</li>
 *   <li>Gérer les workflows de traitement et d'approbation</li>
 *   <li>Fournir des métriques sur les délais de traitement</li>
 *   <li>Identifier les dossiers nécessitant une attention particulière</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 */
public enum DossierStatus {

    /**
     * Dossier en cours de préparation par l'utilisateur.
     *
     * <p>Ce statut indique qu'un dossier de visa a été créé mais n'est pas encore
     * soumis pour traitement. L'utilisateur peut encore modifier les informations,
     * ajouter des documents et compléter les détails nécessaires.</p>
     *
     * <p>Les dossiers avec ce statut peuvent être :
     * <ul>
     *   <li>Modifiés et complétés par l'utilisateur</li>
     *   <li>Supprimés si nécessaire</li>
     *   <li>Soumis pour traitement quand ils sont complets</li>
     * </ul></p>
     *
     * <p>C'est le statut initial de tous les nouveaux dossiers créés.</p>
     */
    DRAFT,

    /**
     * Dossier soumis pour traitement par l'utilisateur.
     *
     * <p>Ce statut indique qu'un dossier a été officiellement soumis par
     * l'utilisateur et est maintenant en attente de traitement par les
     * agents VisApp. À ce stade, les modifications ne sont plus possibles.</p>
     *
     * <p>Lorsqu'un dossier passe à ce statut :
     * <ul>
     *   <li>La date de soumission est enregistrée</li>
     *   <li>Le dossier est verrouillé pour modification</li>
     *   <li>Les agents sont notifiés de la nouvelle soumission</li>
     *   <li>Le processus de traitement commence</li>
     * </ul></p>
     */
    SUBMITTED,

    /**
     * Dossier en cours d'examen par un agent VisApp.
     *
     * <p>Ce statut indique qu'un dossier a été assigné à un agent pour
     * examen et traitement. L'agent examine les documents, vérifie
     * la conformité et peut demander des informations supplémentaires.</p>
     *
     * <p>Pendant cette phase :
     * <ul>
     *   <li>L'agent peut demander des clarifications à l'utilisateur</li>
     *   <li>Des documents supplémentaires peuvent être requis</li>
     *   <li>Le dossier est verrouillé pour modification</li>
     *   <li>L'utilisateur est notifié du début du traitement</li>
     * </ul></p>
     */
    IN_REVIEW,

    /**
     * Dossier approuvé et visa accordé.
     *
     * <p>Ce statut indique qu'un dossier a été examiné et approuvé
     * par un agent VisApp. Le visa est accordé et l'utilisateur peut
     * procéder aux étapes suivantes de son processus.</p>
     *
     * <p>Lorsqu'un dossier est approuvé :
     * <ul>
     *   <li>L'utilisateur reçoit une notification de succès</li>
     *   <li>Les instructions suivantes sont fournies</li>
     *   <li>Le dossier est archivé comme référence</li>
     *   <li>Les documents associés sont marqués comme vérifiés</li>
     * </ul></p>
     *
     * <p>C'est un statut final qui ne peut plus être modifié.</p>
     */
    APPROVED,

    /**
     * Dossier rejeté par un agent VisApp.
     *
     * <p>Ce statut indique qu'un dossier a été examiné mais rejeté
     * comme non conforme aux exigences. Le visa n'est pas accordé
     * et l'utilisateur doit corriger les problèmes identifiés.</p>
     *
     * <p>Lorsqu'un dossier est rejeté :
     * <ul>
     *   <li>L'utilisateur reçoit une notification avec les raisons du rejet</li>
     *   <li>Des instructions de correction sont fournies</li>
     *   <li>L'utilisateur peut soumettre une nouvelle version</li>
     *   <li>Le dossier peut être réouvert pour corrections</li>
     * </ul></p>
     *
     * <p>Ce statut peut être temporaire si l'utilisateur corrige les problèmes.</p>
     */
    REJECTED,

    PENDING
}
