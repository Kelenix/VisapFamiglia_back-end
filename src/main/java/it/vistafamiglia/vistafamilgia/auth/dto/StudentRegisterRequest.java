package it.vistafamiglia.vistafamilgia.auth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Data
public class StudentRegisterRequest {

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String password;

    @NotBlank(message = "La confirmation du mot de passe est obligatoire")
    private String confirmPassword;

    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;

    @NotBlank(message = "Le nom de famille est obligatoire")
    private String lastName;

    @NotNull(message = "La date de naissance est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    @NotBlank(message = "Le pays de naissance est obligatoire")
    private String birthCountry;

    @NotBlank(message = "Le pays de dépôt de visa est obligatoire")
    private String visaDepositCountry;

    @NotBlank(message = "Le niveau d'études actuel est obligatoire")
    private String currentStudyLevel;

    private String preferredLanguage = "fr";

    private LanguageCertificateRequest languageCertificate;

    @Data
    public static class LanguageCertificateRequest {
        private String filename;
        private String certificateType;
        private String level;
        private String score;
    }
}

