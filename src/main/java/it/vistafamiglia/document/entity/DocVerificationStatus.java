package it.vistafamiglia.document.entity;

/**
 * Énumération des statuts de vérification des documents dans le système VisApp Famiglia.
 *
 * <p>Cette énumération définit les états possibles d'un document tout au long
 * de son processus de vérification par les administrateurs et agents VisApp.
 * Le statut suit un workflow logique qui reflète le processus de validation
 * des documents soumis par les utilisateurs.</p>
 *
 * <p>Les statuts de vérification sont utilisés pour :
 * <ul>
 *   <li>Suivre l'état de traitement des documents</li>
 *   <li>Déclencher des notifications appropriées aux utilisateurs</li>
 *   <li>Gérer les workflows de validation et d'approbation</li>
 *   <li>Fournir des métriques sur les délais de traitement</li>
 *   <li>Identifier les documents nécessitant une attention particulière</li>
 * </ul></p>
 *
 * <p>Le workflow typique d'un document est : UPLOADED → IN_REVIEW → VERIFIED/REJECTED</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Document
 */
public enum DocVerificationStatus {

    /**
     * Document nouvellement uploadé, en attente de vérification.
     *
     * <p>Ce statut indique qu'un document a été uploadé avec succès par
     * l'utilisateur mais n'a pas encore été examiné par un administrateur
     * ou un agent VisApp. C'est le statut initial de tous les documents.</p>
     *
     * <p>Les documents avec ce statut apparaissent dans la file d'attente
     * de vérification et peuvent déclencher des notifications aux agents
     * responsables de la validation.</p>
     */
    UPLOADED,

    /**
     * Document en cours d'examen par un agent ou administrateur.
     *
     * <p>Ce statut indique qu'un document a été assigné à un agent
     * pour vérification et est actuellement en cours d'examen. L'agent
     * peut demander des informations supplémentaires ou des clarifications
     * à l'utilisateur si nécessaire.</p>
     *
     * <p>Les documents avec ce statut sont verrouillés pour modification
     * et l'utilisateur est notifié que son document est en cours de traitement.</p>
     */
    IN_REVIEW,

    /**
     * Document vérifié et approuvé par un agent ou administrateur.
     *
     * <p>Ce statut indique qu'un document a été examiné et validé
     * comme conforme aux exigences. Le document est maintenant considéré
     * comme officiel et peut être utilisé dans le processus de demande de visa.</p>
     *
     * <p>Lorsqu'un document passe à ce statut, l'utilisateur est notifié
     * de l'approbation et peut procéder aux étapes suivantes de sa demande.</p>
     */
    VERIFIED,

    /**
     * Document rejeté par un agent ou administrateur.
     *
     * <p>Ce statut indique qu'un document a été examiné mais rejeté
     * comme non conforme aux exigences. Le rejet peut être dû à des
     * problèmes de format, de contenu, d'authenticité ou d'autres critères.</p>
     *
     * <p>Lorsqu'un document est rejeté, l'utilisateur est notifié
     * avec les raisons du rejet et les actions correctives à entreprendre.
     * L'utilisateur peut alors soumettre une nouvelle version du document.</p>
     */
    REJECTED,

    /**
     * Document archivé après la clôture du dossier associé (APPROVED ou REJECTED).
     *
     * <p>Ce statut préserve les documents sans les supprimer lorsqu'un dossier
     * est finalisé. Les documents archivés restent consultables pour l'audit
     * mais ne sont plus modifiables.</p>
     */
    ARCHIVED
}
