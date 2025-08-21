package it.vistafamiglia.vistafamilgia.student.entity;

import it.vistafamiglia.vistafamilgia.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité représentant le profil étudiant dans le système VisApp.
 *
 * <p>Cette classe encapsule toutes les informations spécifiques à un étudiant
 * nécessaires pour le processus de demande de visa. Elle maintient une relation
 * {@code @OneToOne} avec l'entité {@link User}, garantissant qu'un utilisateur
 * ne peut avoir qu'un seul profil étudiant.</p>
 *
 * <p>Le profil étudiant contient des informations critiques comme la date de naissance,
 * le pays de naissance et le pays de soumission du visa, qui sont utilisées pour
 * déterminer l'éligibilité et les exigences spécifiques.</p>
 *
 * <p>La classe utilise Lombok pour réduire le code boilerplate et inclut une
 * méthode métier {@link #isMinor()} pour calculer dynamiquement le statut mineur.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 * @see User
 */
@Entity
@Table(name = "student_profile")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {

    /**
     * Identifiant unique du profil étudiant.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     *
     * <p>La colonne est définie comme BINARY(16) pour optimiser le stockage
     * et les performances des requêtes sur les bases de données MySQL.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    /**
     * Relation avec l'utilisateur propriétaire du profil.
     *
     * <p>Cette relation {@code @OneToOne} garantit qu'un utilisateur ne peut
     * avoir qu'un seul profil étudiant et vice versa. La relation est obligatoire
     * ({@code optional = false}), ce qui signifie qu'un profil étudiant doit
     * toujours être associé à un utilisateur valide.</p>
     *
     * <p>Cette relation permet d'accéder facilement aux informations de l'utilisateur
     * (nom, email, préférences linguistiques) depuis le profil étudiant.</p>
     */
    @OneToOne(optional = false)
    private User user;

    /**
     * Date de naissance de l'étudiant.
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Calculer l'âge actuel de l'étudiant</li>
     *   <li>Déterminer le statut mineur via la méthode {@link #isMinor()}</li>
     *   <li>Valider l'éligibilité pour certains types de visa</li>
     *   <li>Déterminer les exigences d'accompagnement pour les mineurs</li>
     * </ul></p>
     *
     * <p>Cette valeur peut être {@code null} si le profil n'est pas encore complété.</p>
     */
    private LocalDate birthDate;

    /**
     * Pays de naissance de l'étudiant.
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Déterminer la nationalité de l'étudiant</li>
     *   <li>Évaluer les exigences spécifiques au pays d'origine</li>
     *   <li>Faciliter les procédures administratives</li>
     *   <li>Déterminer les exigences linguistiques</li>
     * </ul></p>
     *
     * <p>Cette valeur peut être {@code null} si le profil n'est pas encore complété.</p>
     */
    private String birthCountry;

    /**
     * Pays où le visa sera soumis.
     *
     * <p>Cette information est cruciale pour :
     * <ul>
     *   <li>Déterminer les exigences spécifiques du pays de destination</li>
     *   <li>Identifier les procédures administratives applicables</li>
     *   <li>Évaluer les délais de traitement</li>
     *   <li>Déterminer les exigences linguistiques et culturelles</li>
     *   <li>Identifier les exigences d'hébergement pour les mineurs</li>
     * </ul></p>
     *
     * <p>Cette valeur peut être {@code null} si le profil n'est pas encore complété.</p>
     */
    private String visaSubmissionCountry;


    /**
     * Détermine si l'étudiant est mineur (< 18 ans).
     *
     * <p>Cette méthode métier calcule dynamiquement le statut mineur en comparant
     * la date de naissance avec la date actuelle. Si la date de naissance n'est
     * pas définie, la méthode retourne {@code false} par sécurité.</p>
     *
     * <p>Le statut mineur est crucial pour :
     * <ul>
     *   <li>Déterminer les exigences d'accompagnement</li>
     *   <li>Identifier les besoins d'hébergement familial</li>
     *   <li>Déclencher des alertes pour les agents VisApp</li>
     *   <li>Adapter l'interface utilisateur et les messages</li>
     * </ul></p>
     *
     * @return {@code true} si l'étudiant est mineur (< 18 ans), {@code false} sinon
     */
    public boolean isMinor() {
        if (birthDate == null) return false;
        return java.time.Period.between(birthDate, java.time.LocalDate.now()).getYears() < 18;
    }
}


