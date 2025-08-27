package it.vistafamiglia.vistafamilgia.parent.entity;

/**
 * Énumération des statuts de vérification pour les liens parent-enfant dans le système VisApp Famiglia.
 *
 * <p>Cette énumération définit les états possibles d'un lien de parenté entre un utilisateur
 * parent et un utilisateur enfant (étudiant). Elle gère le processus de vérification
 * et d'approbation des relations familiales dans le système.</p>
 *
 * <p>Le workflow de vérification suit un processus en trois étapes :
 * <ul>
 *   <li><strong>Demande initiale :</strong> Un parent demande à être lié à un enfant</li>
 *   <li><strong>Vérification :</strong> Un agent ou administrateur examine la demande</li>
 *   <li><strong>Décision finale :</strong> Approbation ou rejet de la relation</li>
 * </ul></p>
 *
 * <p>Cette énumération est utilisée pour :
 * <ul>
 *   <li>Suivre l'état des demandes de liaison parent-enfant</li>
 *   <li>Gérer les permissions d'accès aux informations familiales</li>
 *   <li>Contrôler l'accès aux fonctionnalités réservées aux parents</li>
 *   <li>Maintenir la traçabilité des décisions de vérification</li>
 *   <li>Supporter les workflows de modération et d'approbation</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see ParentLink
 */
public enum VerificationStatus {

    /**
     * Demande de liaison parent-enfant en attente de vérification.
     *
     * <p>Ce statut indique qu'un parent a demandé à être lié à un enfant,
     * mais que la relation n'a pas encore été vérifiée par un agent ou
     * administrateur VisApp.</p>
     *
     * <p>Pendant cette phase :
     * <ul>
     *   <li>La relation parent-enfant n'est pas encore active</li>
     *   <li>Le parent ne peut pas accéder aux informations de l'enfant</li>
     *   <li>L'enfant peut voir la demande en attente</li>
     *   <li>Un agent doit examiner et valider la demande</li>
     * </ul></p>
     *
     * <p>C'est le statut initial de toutes les nouvelles demandes de liaison.</p>
     */
    PENDING,

    /**
     * Liaison parent-enfant vérifiée et approuvée.
     *
     * <p>Ce statut indique qu'un agent ou administrateur a vérifié
     * et approuvé la relation parent-enfant. La liaison est maintenant
     * active et le parent peut accéder aux informations appropriées.</p>
     *
     * <p>Lorsqu'une liaison est vérifiée :
     * <ul>
     *   <li>Le parent peut accéder aux informations de l'enfant</li>
     *   <li>Les fonctionnalités parentales sont activées</li>
     *   <li>La date de vérification est enregistrée</li>
     *   <li>La relation est considérée comme officielle</li>
     * </ul></p>
     *
     * <p>C'est un statut final qui active pleinement la relation parent-enfant.</p>
     */
    VERIFIED,

    /**
     * Liaison parent-enfant rejetée lors de la vérification.
     *
     * <p>Ce statut indique qu'un agent ou administrateur a examiné
     * la demande de liaison et l'a rejetée. La relation n'est pas
     * établie et le parent ne peut pas accéder aux informations de l'enfant.</p>
     *
     * <p>Lorsqu'une liaison est rejetée :
     * <ul>
     *   <li>La relation parent-enfant n'est pas établie</li>
     *   <li>Le parent ne peut pas accéder aux informations de l'enfant</li>
     *   <li>La date de rejet est enregistrée</li>
     *   <li>Une nouvelle demande peut être soumise si nécessaire</li>
     * </ul></p>
     *
     * <p>Ce statut peut être temporaire si le parent corrige les problèmes
     * et soumet une nouvelle demande de liaison.</p>
     */
    REJECTED
}
