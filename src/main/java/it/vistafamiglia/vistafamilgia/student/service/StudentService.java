package it.vistafamiglia.vistafamilgia.student.service;

import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import it.vistafamiglia.vistafamilgia.student.repository.StudentProfileRepository;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Service de gestion des profils étudiants.
 *
 * <p>Ce service gère toutes les opérations liées aux profils étudiants :
 * création, mise à jour, récupération et analyse du statut mineur.
 * Il fournit également des méthodes pour identifier les étudiants
 * nécessitant un accompagnement spécial.</p>
 *
 * <p>Le service utilise des transactions pour garantir la cohérence
 * des données et optimise les lectures avec l'annotation {@code @Transactional(readOnly = true)}.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Service
@RequiredArgsConstructor
public class StudentService {

    /** Repository pour l'accès aux données des profils étudiants */
    private final StudentProfileRepository repository;


    /**
     * Récupère le profil étudiant associé à un utilisateur.
     *
     * <p>Cette méthode recherche le profil étudiant correspondant à l'utilisateur
     * spécifié. Si aucun profil n'existe, {@code null} est retourné.</p>
     *
     * @param user L'utilisateur pour lequel récupérer le profil
     * @return Le profil étudiant ou {@code null} s'il n'existe pas
     */
    @Transactional(readOnly = true)
    public StudentProfile getByUser(User user) {
        return repository.findByUser(user).orElse(null);
    }

    /**
     * Crée ou met à jour le profil étudiant.
     *
     * <p>Cette méthode utilise une stratégie "esistProfile" : si un profil existe déjà
     * pour l'utilisateur, il est mis à jour ; sinon, un nouveau profil est créé.
     * Les informations de base (date de naissance, pays de naissance, pays de soumission)
     * sont toujours mises à jour.</p>
     *
     * @param user L'utilisateur propriétaire du profil
     * @param birthDate La date de naissance de l'étudiant
     * @param birthCountry Le pays de naissance de l'étudiant
     * @param visaSubmissionCountry Le pays où le visa sera soumis
     * @return Le profil étudiant créé ou mis à jour
     */
    @Transactional
    public StudentProfile esistProfile(User user, LocalDate birthDate, String birthCountry, String visaSubmissionCountry) {
        StudentProfile profile = repository.findByUser(user).orElseGet(() -> StudentProfile.builder().user(user).build());
        profile.setBirthDate(birthDate);
        profile.setBirthCountry(birthCountry);
        profile.setVisaSubmissionCountry(visaSubmissionCountry);
        return repository.save(profile);
    }

    /**
     * Récupère tous les profils étudiants.
     *
     * @return liste de tous les StudentProfile
     */
    @Transactional(readOnly = true)
    public List<StudentProfile> getAllProfiles() {
        return repository.findAll();
    }

    /**
     * Met à jour le profil étudiant de l'utilisateur connecté.
     * Retourne le profil mis à jour ou lève une exception si absent.
     */
    @Transactional
    public StudentProfile updateProfile(User user,
                                        String firstName,
                                        String lastName,
                                        LocalDate birthDate,
                                        String birthCountry,
                                        String visaSubmissionCountry,
                                        String currentStudyLevel,
                                        String languageLevel) {
        StudentProfile profile = repository.findByUser(user).orElse(null);
        if (profile == null) {
            // créer minimalement si non présent, pour éviter 404 récurrent
            profile = StudentProfile.builder().user(user).build();
        }
        if (firstName != null) profile.setFirstName(firstName);
        if (lastName != null) profile.setLastName(lastName);
        if (birthDate != null) profile.setBirthDate(birthDate);
        if (birthCountry != null) profile.setBirthCountry(birthCountry);
        if (visaSubmissionCountry != null) profile.setVisaSubmissionCountry(visaSubmissionCountry);
        //                                           if (currentStudyLevel != null) profile.setCurrentStudyLevel(currentStudyLevel);
        if (languageLevel != null) profile.setLanguageLevel(languageLevel);
        return repository.save(profile);
    }

    /**
     * Supprime le profil étudiant de l'utilisateur connecté (idempotent).
     */
    @Transactional
    public void deleteProfile(User user) {
        repository.findByUser(user).ifPresent(repository::delete);
    }

    /**
     * Vérifie si l'étudiant est mineur et retourne les recommandations appropriées.
     *
     * <p>Cette méthode analyse la date de naissance de l'étudiant pour déterminer
     * s'il est mineur (< 18 ans) et génère des recommandations spécifiques
     * pour son accompagnement. Si l'étudiant est mineur, il est recommandé
     * de contacter un agent VisApp pour l'hébergement familial.</p>
     *
     * @param user L'utilisateur étudiant à vérifier
     * @return Une réponse contenant le statut mineur et les recommandations
     */

    @Transactional(readOnly = true)
    public MinorStatusResponse checkMinorStatus(User user) {
        StudentProfile profile = getByUser(user);
        if(profile == null || profile.getBirthCountry() == null) {
            return MinorStatusResponse.builder()
                    .isMinor(false)
                    .message("Profile étudiant incomplet")
                    .build();
        }
        boolean isMinor = profile.isMinor();
        if (isMinor) {
            return MinorStatusResponse.builder()
                    .isMinor(true)
                    .message("ATTENTION: Vous êtes mineur (< 18 ans)")
                    .recommendation("Nous vous recommandons de contacter un Agent VisApp pour l'hébergement familial")
                    .requiresAgentContact(true)
                    .build();
        } else {
            return MinorStatusResponse.builder()
                    .isMinor(false)
                    .message("Vous pouvez poursuivre normalement")
                    .recommendation("Passez à l'étape suivante")
                    .requiresAgentContact(false)
                    .build();

        }
    }

    /**
     * DTO pour la réponse du statut mineur.
     *
     * <p>Cette classe interne encapsule toutes les informations nécessaires
     * pour communiquer le statut mineur d'un étudiant et les recommandations
     * associées.</p>
     *
     * @author VisApp Team
     * @version 1.0
     */
    @Setter
    @Getter
    public static class MinorStatusResponse {
        // Getters et Setters
        /** Indique si l'étudiant est mineur (< 18 ans) */
        private boolean isMinor;

        /** Message principal décrivant le statut */
        private String message;

        /** Recommandation spécifique pour l'étudiant */
        private String recommendation;

        /** Indique si un contact avec un agent est requis */
        private boolean requiresAgentContact;

        /**
         * Builder pour créer des instances de MinorStatusResponse.
         *
         * @return Une nouvelle instance du builder
         */
        public static MinorStatusResponseBuilder builder() {
            return new MinorStatusResponseBuilder();
        }

        /**
         * Builder pattern pour MinorStatusResponse.
         *
         * <p>Permet la construction fluide d'instances MinorStatusResponse
         * avec une API claire et lisible.</p>
         *
         * @author VisApp Team
         */
        public static class MinorStatusResponseBuilder {
            private MinorStatusResponse response = new MinorStatusResponse();

            public MinorStatusResponseBuilder isMinor(boolean isMinor) {
                response.isMinor = isMinor;
                return this;
            }

            public MinorStatusResponseBuilder message(String message) {
                response.message = message;
                return this;
            }

            public MinorStatusResponseBuilder recommendation(String recommendation) {
                response.recommendation = recommendation;
                return this;
            }

            public MinorStatusResponseBuilder requiresAgentContact(boolean requiresAgentContact) {
                response.requiresAgentContact = requiresAgentContact;
                return this;
            }

            public MinorStatusResponse build() {
                return response;
            }
        }
    }
}
