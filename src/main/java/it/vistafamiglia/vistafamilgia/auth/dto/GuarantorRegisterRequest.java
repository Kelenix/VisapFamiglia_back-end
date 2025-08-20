package it.vistafamiglia.vistafamilgia.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO pour l'inscription d'un garant/conseiller dans le système
 *
 * Un garant est une personne qui s'engage à accompagner et soutenir un étudiant
 * dans son processus de visa. Cela peut être :
 * - Un conseiller académique
 * - Un tuteur professionnel
 * - Un accompagnateur légal
 * - Un garant financier
 *
 * Cette classe contient toutes les informations nécessaires pour créer un compte garant
 * avec validation des données et gestion des preuves de revenus.
 */

@Setter
@Getter
public class GuarantorRegisterRequest {

    /**
     * Prénom du garant - obligatoire, entre 2 et 50 caractères
     */
    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String firstName;

    /**
     * Nom de famille du garant - obligatoire, entre 2 et 50 caractères
     */
    @NotBlank(message = "Le nom de famille est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom de famille doit contenir entre 2 et 50 caractères")
    private String lastName;

    /**
     * Email du garant - obligatoire, format email valide
     * Sert d'identifiant unique pour la connexion
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    /**
     * Mot de passe du garant - obligatoire, minimum 6 caractères
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String password;

    /**
     * Confirmation du mot de passe - obligatoire
     * Doit correspondre au mot de passe pour validation
     */
    @NotBlank(message = "La confirmation du mot de passe est obligatoire")
    private String confirmPassword;

    /**
     * Profession du garant - obligatoire
     * Indique le domaine d'expertise et la capacité d'accompagnement
     */
    @NotBlank(message = "La profession est obligatoire")
    private String profession;

    /**
     * Pays de résidence du garant - obligatoire
     * Important pour la validité juridique et la proximité géographique
     */
    @NotBlank(message = "Le pays de résidence est obligatoire")
    private String countryOfResidence;

    /**
     * Revenus annuels du garant - obligatoire, valeur positive
     * Utilisé pour évaluer la capacité financière d'accompagnement
     */
    @NotNull(message = "Les revenus annuels sont obligatoires")
    @Positive(message = "Les revenus annuels doivent être positifs")
    private Double annualIncome;

    /**
     * Document de preuve des revenus - optionnel
     * URL ou nom du fichier uploadé pour justifier les revenus déclarés
     */
    private String incomeProofDocument; // URL ou nom du fichier uploadé

    // Constructeurs
    public GuarantorRegisterRequest() {}

    /**
     * Constructeur complet avec tous les paramètres
     *
     * @param firstName Prénom du garant
     * @param lastName Nom de famille du garant
     * @param email Email unique du garant
     * @param password Mot de passe sécurisé
     * @param confirmPassword Confirmation du mot de passe
     * @param profession Profession/expertise du garant
     * @param countryOfResidence Pays de résidence
     * @param annualIncome Revenus annuels
     * @param incomeProofDocument Preuve des revenus
     */
    public GuarantorRegisterRequest(String firstName, String lastName, String email, String password,
                                    String confirmPassword, String profession, String countryOfResidence,
                                    Double annualIncome, String incomeProofDocument) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.profession = profession;
        this.countryOfResidence = countryOfResidence;
        this.annualIncome = annualIncome;
        this.incomeProofDocument = incomeProofDocument;
    }

}

