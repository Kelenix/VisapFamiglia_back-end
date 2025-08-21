package it.vistafamiglia.vistafamilgia.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * DTO de requête pour la création ou mise à jour d'un profil étudiant.
 *
 * <p>Cette classe encapsule les données nécessaires pour créer ou mettre à jour
 * un profil étudiant. Elle utilise des annotations de validation Jakarta pour
 * garantir l'intégrité des données avant traitement.</p>
 *
 * <p>Le nom "Upsert" indique que cette requête peut être utilisée pour :
 * <ul>
 *   <li>Créer un nouveau profil étudiant s'il n'existe pas</li>
 *   <li>Mettre à jour un profil existant avec de nouvelles informations</li>
 * </ul></p>
 *
 * <p>Les validations garantissent que toutes les informations essentielles
 * sont fournies avant le traitement de la requête.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Setter
@Getter
public class UpsertStudentProfileRequest {

    /**
     * Date de naissance de l'étudiant.
     *
     * <p>Cette information est obligatoire et utilisée pour :
     * <ul>
     *   <li>Calculer l'âge de l'étudiant</li>
     *   <li>Déterminer si l'étudiant est mineur (< 18 ans)</li>
     *   <li>Valider l'éligibilité pour certains types de visa</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotNull} garantit que cette valeur est toujours fournie.</p>
     */
    @NotNull
    private LocalDate birthDate;

    /**
     * Pays de naissance de l'étudiant.
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Déterminer la nationalité de l'étudiant</li>
     *   <li>Évaluer les exigences spécifiques au pays d'origine</li>
     *   <li>Faciliter les procédures administratives</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotBlank} garantit qu'une chaîne non vide est fournie.</p>
     */
    @NotBlank
    private String birthCountry;

    /**
     * Pays où le visa sera soumis.
     *
     * <p>Cette information est cruciale pour :
     * <ul>
     *   <li>Déterminer les exigences spécifiques du pays de destination</li>
     *   <li>Identifier les procédures administratives applicables</li>
     *   <li>Évaluer les délais de traitement</li>
     *   <li>Déterminer les exigences linguistiques</li>
     * </ul></p>
     *
     * <p>La validation {@code @NotBlank} garantit qu'une chaîne non vide est fournie.</p>
     */
    @NotBlank
    private String visaSubmissionCountry;

}
