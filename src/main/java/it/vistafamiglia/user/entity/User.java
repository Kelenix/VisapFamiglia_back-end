package it.vistafamiglia.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.Instant;
import java.util.*;

/**
 * Entité principale représentant un utilisateur dans le système
 *
 * Cette classe implémente UserDetails de Spring Security pour l'intégration
 * avec le système d'authentification et d'autorisation. Elle représente
 * la table "users" en base de données et contient toutes les informations
 * de base d'un utilisateur.
 *
 * Caractéristiques principales :
 * - Identifiant unique UUID pour la sécurité
 * - Email unique comme nom d'utilisateur
 * - Mots de passe hashés avec BCrypt
 * - Système de rôles multiples (étudiant, parent, garant, etc.)
 * - Informations de profil personnalisables
 * - Support multilingue et fonctionnalités premium
 *
 * Utilise Lombok pour réduire le code boilerplate et JPA pour la persistance.
 * Implémente UserDetails pour l'intégration Spring Security.
 */

@Getter
@Setter
@Builder
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User implements UserDetails {

    /**
     * Identifiant unique de l'utilisateur
     *
     * Utilise UUID pour :
     * - Éviter les attaques par énumération d'IDs
     * - Permettre la génération d'IDs côté client
     * - Assurer l'unicité globale
     *
     * Stocké en BINARY(16) pour optimiser l'espace et les performances
     */

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Email de l'utilisateur - obligatoire et unique
     *
     * Sert à la fois de :
     * - Identifiant de connexion (username)
     * - Moyen de communication
     * - Identifiant unique dans le système
     *
     * Contrainte unique pour éviter les doublons
     */
    @Column(unique = true, nullable = false)
    private String email;


    /**
     * Prénom de l'utilisateur - optionnel
     *
     * Permet la personnalisation de l'interface et des communications
     * Peut être null pour les comptes système ou temporaires
     */
    @Column(nullable = false)
    private String firstName;

    /**
     * Nom de famille de l'utilisateur - optionnel
     *
     * Utilisé pour l'identification et la communication formelle
     * Peut être null pour les comptes système ou temporaires
     */
    @Column(nullable = false)
    private String lastName;


    /**
     * Hash du mot de passe - obligatoire
     *
     * Le mot de passe est hashé avec BCrypt avant stockage :
     * - Sécurité renforcée avec salt automatique
     * - Protection contre les fuites de données
     * - Impossibilité de récupérer le mot de passe en clair
     */
    @Column(nullable = false)
    private String passwordHash;

    /**
     * Ensemble des rôles attribués à l'utilisateur
     *
     * Un utilisateur peut avoir plusieurs rôles simultanément :
     * - ROLE_ETUDIANT : Accès aux fonctionnalités étudiant
     * - ROLE_PARENT : Accès aux fonctionnalités parent
     * - ROLE_GARANT : Accès aux fonctionnalités garant
     * - ROLE_AGENT : Accès aux fonctionnalités agent institutionnel
     * - ROLE_STRUCTURE : Accès aux fonctionnalités structure
     * - ROLE_ADMIN : Accès administrateur complet
     *
     * FetchType.EAGER pour charger immédiatement les rôles lors de l'authentification
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name")
    @Builder.Default
    private Set<RoleName> roles = new HashSet<>();

    /**
     * Statut de vérification de l'email - défaut false
     *
     * Indique si l'email de l'utilisateur a été vérifié :
     * - false : Email non vérifié (compte en attente de validation)
     * - true : Email vérifié (compte pleinement actif)
     *
     * Important pour la sécurité et la confiance dans l'identité
     */
    @Builder.Default
    @Column(name = "email_verified")
    private Boolean emailVerified = Boolean.FALSE;

    /**
     * Locale préférée de l'utilisateur
     *
     * Détermine la langue et le format des données :
     * - Interface utilisateur
     * - Notifications et emails
     * - Format des dates et nombres
     * - Devise et unités de mesure
     */
    @Column(name = "preferred_locale")
    private String preferredLocale;

    /**
     * Statut des fonctionnalités premium - défaut false
     *
     * Indique si l'utilisateur a accès aux fonctionnalités avancées :
     * - false : Compte standard (fonctionnalités de base)
     * - true : Compte premium (fonctionnalités avancées)
     *
     * Permet la monétisation et la différenciation des services
     */
    @Builder.Default
    @Column(name = "premium_active")
    private Boolean premiumActive = Boolean.FALSE;

    /**
     * Date et heure de création du compte
     *
     * Initialisé automatiquement à la création :
     * - Audit et traçabilité
     * - Gestion des comptes inactifs
     * - Statistiques d'inscription
     *
     * Utilise Instant pour la précision temporelle
     */
    @Builder.Default
    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Builder.Default
    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();

    // ── Soft Delete ──────────────────────────────────────────
    /** true = compte supprimé de façon logique (soft delete) */
    @Builder.Default
    @Column(name = "deleted", nullable = false, columnDefinition = "boolean not null default false")
    private Boolean deleted = false;

    /** Date/heure de la suppression logique */
    @Column(name = "deleted_at")
    private Instant deletedAt;

    /** Raison de la suppression (audit trail) */
    @Column(name = "deleted_reason", length = 500)
    private String deletedReason;

    /**
     * Code secret pour l'authentification des agents
     *
     * Utilisé uniquement pour les agents pour une authentification renforcée :
     * - Généré automatiquement lors de la création par l'admin
     * - Requis en plus du mot de passe pour la connexion agent
     * - Unique et sécurisé pour chaque agent
     */
    @Column(name = "secret_code", unique = true)
    private String secretCode;

    /** Code secret en clair, utilisé uniquement au moment de la création pour retour admin. Non persisté. */
    @Transient
    private String clearSecretCode;

    /**
     * Statut d'activation de la messagerie - défaut false
     *
     * Indique si l'utilisateur a activé la messagerie avec un code d'activation :
     * - false : Messagerie non activée (nécessite un code d'activation)
     * - true : Messagerie activée (accès libre à la messagerie)
     *
     * Permet de contrôler l'accès à la messagerie pour les étudiants
     */
    @Builder.Default
    @Column(name = "messaging_activated")
    private Boolean messagingActivated = Boolean.FALSE;

    /**
     * Statut d'activation du compte - défaut true pour tous sauf les garants
     *
     * Indique si le compte utilisateur est activé et peut se connecter :
     * - false : Compte inactif (ne peut pas se connecter, en attente d'activation par l'admin)
     * - true : Compte actif (peut se connecter normalement)
     *
     * Pour les garants : le compte est créé comme inactif et doit être activé par l'administrateur
     * Pour les autres utilisateurs : le compte est actif par défaut
     */
    @Builder.Default
    @Column(name = "account_activated")
    private Boolean accountActivated = Boolean.TRUE;

    /**
     * Retourne les autorités Spring Security basées sur les rôles
     *
     * Convertit les rôles métier en autorités Spring Security :
     * - ROLE_ETUDIANT → SimpleGrantedAuthority("ROLE_ETUDIANT")
     * - ROLE_ADMIN → SimpleGrantedAuthority("ROLE_ADMIN")
     *
     * Utilisé par Spring Security pour l'autorisation
     *
     * @return Collection des autorités de l'utilisateur
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (roles == null) return List.of();
        return roles.stream().map(r -> new SimpleGrantedAuthority(r.name())).toList();
    }

    /**
     * Retourne le hash du mot de passe pour Spring Security
     *
     * @return Hash BCrypt du mot de passe
     */
    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Compte supprimé logiquement → accès bloqué
        if (Boolean.TRUE.equals(deleted)) return false;
        // Garant non encore activé par l'admin → accès bloqué
        if (roles != null && roles.contains(RoleName.ROLE_GARANT)) {
            return accountActivated != null && accountActivated;
        }
        return true;
    }

    /** Helper : soft-delete du compte */
    public void softDelete(String reason) {
        this.deleted      = true;
        this.deletedAt    = Instant.now();
        this.deletedReason = reason;
        this.updatedAt    = Instant.now();
    }
}
