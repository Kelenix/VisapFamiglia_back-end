package it.vistafamiglia.parent.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entité représentant le profil parent dans le système VisApp.
 *
 * <p>Cette classe encapsule toutes les informations spécifiques à un parent
 * nécessaires pour le processus de suivi des dossiers de visa de leurs enfants.
 * Elle maintient une relation {@code @OneToOne} avec l'entité {@link User},
 * garantissant qu'un utilisateur ne peut avoir qu'un seul profil parent.</p>
 *
 * <p>Le profil parent contient des informations critiques comme le numéro de téléphone,
 * la relation avec l'étudiant, et les préférences de communication.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 * @see User
 */
@Entity
@Table(name = "parent_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentProfile {

    /**
     * Identifiant unique du profil parent.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Relation avec l'utilisateur propriétaire du profil.
     */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Prénom du parent - obligatoire
     *
     * Utilisé pour l'identification et la communication personnalisée
     */
    @Column(name = "first_name", nullable = false)
    private String firstName;

    /**
     * Nom de famille du parent - obligatoire
     *
     * Utilisé pour l'identification et la vérification de l'identité
     */
    @Column(name = "last_name", nullable = false)
    private String lastName;

    /**
     * Numéro de téléphone du parent - optionnel
     *
     * Permet la communication directe et la vérification d'identité
     * Format international recommandé (ex: +237 6 12 34 56 78)
     */
    @Column(name = "phone")
    private String phone;

    /**
     * Relation avec l'étudiant - obligatoire
     *
     * Définit le type de lien familial (père, mère, tuteur, etc.)
     * Important pour la validation des droits d'accès
     */
    @Column(name = "relationship_with_student", nullable = false)
    private String relationshipWithStudent;

    /**
     * Langue préférée du parent - optionnel
     *
     * Utilisée pour les communications et l'interface utilisateur
     * Valeur par défaut : "fr"
     */
    @Column(name = "preferred_language")
    @Builder.Default
    private String preferredLanguage = "fr";

    /**
     * Adresse complète du parent - optionnel
     *
     * Utilisée pour :
     * - La vérification d'identité
     * - Les communications postales
     * - La validation des documents
     */
    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    /**
     * Profession du parent - optionnel
     *
     * Utilisée pour :
     * - La vérification de la capacité financière
     * - La validation des documents de garantie
     */
    @Column(name = "profession")
    private String profession;

    /**
     * Indique si le parent est actif - par défaut true
     *
     * Un parent inactif ne peut pas accéder aux fonctionnalités
     * mais ses données sont conservées pour l'audit
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
