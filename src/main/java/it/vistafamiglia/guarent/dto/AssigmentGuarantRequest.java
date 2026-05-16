package it.vistafamiglia.guarent.dto;

import it.vistafamiglia.guarent.entity.GuarantAssignment;
import it.vistafamiglia.guarent.service.GuarantAssignmentService;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * DTO de requête pour l'assignation d'un garant à un dossier de visa dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les données nécessaires pour assigner un garant
 * à un dossier de visa spécifique. Elle utilise des annotations de validation
 * Jakarta pour garantir l'intégrité des données avant traitement.</p>
 *
 * <p>L'assignation d'un garant est une étape cruciale du processus de visa
 * qui établit la responsabilité financière et morale sur le dossier. Une fois
 * assigné, le garant est notifié et doit prendre une décision sur son engagement.</p>
 *
 * <p>Cette classe est utilisée dans le processus de workflow d'assignation
 * des garants, permettant aux agents et administrateurs VisApp de désigner
 * des garants appropriés pour les dossiers de visa selon les exigences
 * du pays de destination et le type de visa demandé.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see GuarantAssignment
 * @see GuarantAssignmentService#assign
 */
@Data
public class AssigmentGuarantRequest {

    /**
     * Identifiant unique de l'utilisateur garant à assigner.
     *
     * <p>Ce champ spécifie l'utilisateur qui sera assigné comme garant
     * pour le dossier de visa. L'identifiant doit correspondre à un
     * utilisateur existant dans le système ayant les qualifications
     * et la capacité financière appropriées pour assumer cette responsabilité.</p>
     *
     * <p>L'importance de ce champ dans le processus inclut :
     * <ul>
     *   <li><strong>Identification du garant :</strong> Détermine l'utilisateur responsable</li>
     *   <li><strong>Validation de l'existence :</strong> Vérification que l'utilisateur existe</li>
     *   <li><strong>Contrôle des qualifications :</strong> Confirmation des capacités du garant</li>
     *   <li><strong>Gestion des responsabilités :</strong> Attribution des obligations de garantie</li>
     *   <li><strong>Traçabilité :</strong> Association claire entre garant et dossier</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotNull} garantit qu'un identifiant valide
     * est fourni, évitant la création d'assignations orphelines ou invalides.</p>
     *
     * <p><strong>Processus de validation :</strong>
     * <ul>
     *   <li>Vérification de l'existence de l'utilisateur dans le système</li>
     *   <li>Confirmation des qualifications et capacités du garant</li>
     *   <li>Vérification de la disponibilité du garant pour de nouveaux engagements</li>
     *   <li>Validation des permissions d'assignation par l'agent demandeur</li>
     * </ul></p>
     *
     * <p><strong>Note de sécurité :</strong> Ce champ ne doit contenir que
     * l'identifiant du garant, et non des informations personnelles
     * sensibles qui pourraient être exposées dans les logs ou l'API.</p>
     *
     * <p><strong>Exigences du garant :</strong>
     * <ul>
     *   <li>Capacité financière suffisante pour l'engagement</li>
     *   <li>Qualifications appropriées selon le type de visa</li>
     *   <li>Disponibilité pour assumer la responsabilité</li>
     *   <li>Conformité aux exigences réglementaires du pays de destination</li>
     * </ul></p>
     */
    @NotNull
    private java.util.UUID guarantId;
}
