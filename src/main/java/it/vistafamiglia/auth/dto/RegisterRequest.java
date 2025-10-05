package it.vistafamiglia.auth.dto;

import it.vistafamiglia.user.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

/**
 * DTO pour l'inscription générique d'un utilisateur dans le système
 *
 * Cette classe permet de créer des comptes utilisateurs avec des rôles personnalisés.
 * Elle est principalement utilisée pour :
 * - Créer des comptes administrateurs
 * - Créer des comptes système
 * - Créer des comptes avec des rôles spécifiques non couverts par les DTOs spécialisés
 *
 * ATTENTION : Cette classe permet l'attribution arbitraire de rôles, ce qui peut
 * présenter des risques de sécurité. Elle doit être utilisée avec précaution et
 * idéalement restreinte aux administrateurs du système.
 *
 * Utilise Lombok @Getter et @Setter pour la génération automatique des accesseurs.
 */

@Data
public class RegisterRequest {

    /**
     * Email de l'utilisateur - obligatoire, format email valide
     * Sert d'identifiant unique pour la connexion et la communication
     */
    @Email
    @NotBlank
    private String email;

    /**
     * Mot de passe de l'utilisateur - obligatoire
     * Doit respecter les règles de sécurité de l'application
     */
    @NotBlank
    private String password;

    /**
     * Prénom de l'utilisateur - obligatoire
     * Utilisé pour l'identification et la communication personnalisée
     */
    @NotBlank
    private String firstName;

    /**
     * Nom de famille de l'utilisateur - obligatoire
     * Utilisé pour l'identification et la vérification de l'identité
     */
    @NotBlank
    private String lastName;

    /**
     * Numéro de téléphone de l'utilisateur - optionnel
     * Permet la communication et la vérification d'identité
     */
    private String phone;

    /**
     * Ensemble des rôles à attribuer à l'utilisateur - optionnel
     * Si non spécifié, l'utilisateur aura le rôle par défaut (USER)
     *
     * Rôles possibles :
     * - STUDENT : Accès aux fonctionnalités étudiant
     * - PARENT : Accès aux fonctionnalités parent
     * - GUARANTOR : Accès aux fonctionnalités garant
     * - ADMIN : Accès administrateur complet
     * - AGENT : Accès agent institutionnel
     */
    private Set<RoleName> roles;
}
