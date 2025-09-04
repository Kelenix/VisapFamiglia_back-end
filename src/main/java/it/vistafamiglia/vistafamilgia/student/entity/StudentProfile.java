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
@Table(name = "student_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {

    /**
     * Identifiant unique du profil étudiant.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    /**
     * Relation avec l'utilisateur propriétaire du profil.
     */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Noms requis par le schéma (NOT NULL)
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    /** Date de naissance de l'étudiant. */
    private LocalDate birthDate;

    /** Pays de naissance de l'étudiant. */
    private String birthCountry;

    /** Pays où le visa sera soumis (colonne: visa_deposit_country). */
    @Column(name = "visa_deposit_country")
    private String visaSubmissionCountry;

    @Column(name = "language_level")
    private String languageLevel;


    public boolean isMinor() {
        if (birthDate == null) return false;
        return java.time.Period.between(birthDate, java.time.LocalDate.now()).getYears() < 18;
    }
}


