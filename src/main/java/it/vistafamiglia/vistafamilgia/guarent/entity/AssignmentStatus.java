package it.vistafamiglia.vistafamilgia.guarent.entity;

/**
 * Énumération des statuts d'assignation d'un garant dans le système VisApp Famiglia.
 *
 * <p>Cette énumération définit les états possibles d'une assignation de garant
 * à un dossier de visa. Elle gère le processus complet depuis l'assignation
 * initiale jusqu'à la finalisation de l'engagement du garant.</p>
 *
 * <p>Le workflow d'assignation suit un processus en quatre étapes :
 * <ul>
 *   <li><strong>Assignation initiale :</strong> Un garant est assigné à un dossier</li>
 *   <li><strong>Acceptation/Rejet :</strong> Le garant accepte ou refuse l'engagement</li>
 *   <li><strong>Finalisation :</strong> L'engagement est complété avec succès</li>
 * </ul></p>
 *
 * <p>Cette énumération est utilisée pour :
 * <ul>
 *   <li>Suivre l'état des assignations de garant</li>
 *   <li>Gérer les permissions d'accès aux dossiers</li>
 *   <li>Contrôler le workflow d'engagement des garants</li>
 *   <li>Maintenir la traçabilité des décisions d'engagement</li>
 *   <li>Supporter les fonctionnalités de suivi et de reporting</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see GuarantAssignment
 */
public enum AssignmentStatus {

    /**
     * Garant assigné à un dossier de visa.
     *
     * <p>Ce statut indique qu'un garant a été officiellement assigné
     * à un dossier de visa par un agent ou administrateur VisApp.
     * Le garant est notifié de cette assignation et doit prendre
     * une décision sur son engagement.</p>
     *
     * <p>Pendant cette phase :
     * <ul>
     *   <li>Le garant reçoit une notification d'assignation</li>
     *   <li>Il peut consulter les détails du dossier</li>
     *   <li>Il doit décider d'accepter ou de refuser l'engagement</li>
     *   <li>L'assignation est en attente de réponse</li>
     * </ul></p>
     *
     * <p>C'est le statut initial de toutes les nouvelles assignations de garant.</p>
     */
    ASSIGNED,

    /**
     * Garant ayant accepté l'engagement sur le dossier.
     *
     * <p>Ce statut indique qu'un garant a examiné le dossier de visa
     * et a officiellement accepté de s'engager comme garant financier
     * ou moral pour l'étudiant demandeur.</p>
     *
     * <p>Lorsqu'un garant accepte l'engagement :
     * <ul>
     *   <li>Il confirme sa responsabilité sur le dossier</li>
     *   <li>Les documents de garantie peuvent être générés</li>
     *   <li>Le processus de visa peut continuer</li>
     *   <li>Le garant a accès aux informations pertinentes</li>
     * </ul></p>
     *
     * <p>Ce statut active les fonctionnalités de garantie et permet
     * la progression du dossier de visa.</p>
     */
    ACCEPTED,

    /**
     * Garant ayant refusé l'engagement sur le dossier.
     *
     * <p>Ce statut indique qu'un garant a examiné le dossier de visa
     * et a officiellement refusé de s'engager comme garant. Cette
     * décision peut être motivée par divers facteurs personnels
     * ou financiers.</p>
     *
     * <p>Lorsqu'un garant refuse l'engagement :
     * <ul>
     *   <li>Il décline sa responsabilité sur le dossier</li>
     *   <li>Le dossier peut nécessiter un nouveau garant</li>
     *   <li>Le processus de visa peut être retardé</li>
     *   <li>L'étudiant doit trouver un autre garant</li>
     * </ul></p>
     *
     * <p>Ce statut peut déclencher la recherche d'un nouveau garant
     * ou la réévaluation du dossier par les agents VisApp.</p>
     */
    REJECTED,

    /**
     * Engagement du garant complété avec succès.
     *
     * <p>Ce statut indique qu'un garant a non seulement accepté
     * l'engagement, mais que toutes les obligations de garantie
     * ont été remplies et que le processus est terminé avec succès.</p>
     *
     * <p>Lorsqu'un engagement est complété :
     * <ul>
     *   <li>Toutes les obligations de garantie sont satisfaites</li>
     *   <li>Le dossier de visa peut être finalisé</li>
     *   <li>Le garant est libéré de ses responsabilités</li>
     *   <li>Le processus est considéré comme terminé</li>
     * </ul></p>
     *
     * <p>C'est un statut final qui indique la réussite complète
     * de l'engagement du garant dans le processus de visa.</p>
     */
    COMPLETED
}
