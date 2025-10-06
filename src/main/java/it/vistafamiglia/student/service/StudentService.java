package it.vistafamiglia.student.service;

import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.student.repository.StudentProfileRepository;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.service.UserService;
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
    
    /** Service pour la gestion des utilisateurs */
    private final UserService userService;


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
     * Crée un profil étudiant minimal pour un utilisateur existant
     * 
     * Cette méthode crée un profil avec seulement les informations de base
     * (nom, prénom). Les autres champs restent null et peuvent être
     * complétés plus tard par l'étudiant via la page de modification.
     *
     * @param user L'utilisateur pour lequel créer le profil
     * @return Le profil étudiant créé
     */
    @Transactional
    public StudentProfile createMinimalProfile(User user) {
        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                // Les autres champs restent null et seront complétés par l'étudiant
                .build();
        return repository.save(profile);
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
     * Supprime le profil étudiant de l'utilisateur connecté.
     * 
     * <p>Cette méthode délègue la suppression complète à UserService.</p>
     */
    @Transactional
    public void deleteProfile(User user) {
        userService.deleteUser(user.getId());
    }

    /**
     * Met à jour le profil d'un étudiant existant
     *
     * Cette méthode permet de mettre à jour les informations de profil
     * d'un étudiant connecté. Seuls les champs fournis dans la requête
     * seront mis à jour, les autres resteront inchangés.
     *
     * Champs modifiables :
     * - firstName : Prénom de l'étudiant
     * - lastName : Nom de famille de l'étudiant
     * - birthDate : Date de naissance
     * - birthCountry : Pays de naissance
     * - visaSubmissionCountry : Pays de soumission de visa
     * - languageLevel : Niveau de langue
     * - phone : Numéro de téléphone
     * - address : Adresse complète
     * - city : Ville de résidence
     * - countryOfResidence : Pays de résidence
     *
     * @param user L'utilisateur étudiant à mettre à jour
     * @param request Les nouvelles données à appliquer
     * @return Le profil étudiant mis à jour
     * @throws IllegalStateException si le profil étudiant n'existe pas
     */
    @Transactional
    public StudentProfile updateProfile(User user, it.vistafamiglia.student.dto.UpdateStudentProfileRequest request) {
        StudentProfile profile = repository.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil étudiant non trouvé"));

        // Mettre à jour seulement les champs fournis (non null)
        if (request.getFirstName() != null) {
            profile.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            profile.setLastName(request.getLastName());
        }
        if (request.getBirthDate() != null) {
            profile.setBirthDate(request.getBirthDate());
        }
        if (request.getBirthCountry() != null) {
            profile.setBirthCountry(request.getBirthCountry());
        }
        if (request.getVisaSubmissionCountry() != null) {
            profile.setVisaSubmissionCountry(request.getVisaSubmissionCountry());
        }
        if (request.getCurrentStudyLevel() != null) {
            profile.setCurrentStudyLevel(request.getCurrentStudyLevel());
        }
        if (request.getPreferredLanguage() != null) {
            profile.setPreferredLanguage(request.getPreferredLanguage());
        }
        if (request.getLanguageLevel() != null) {
            profile.setLanguageLevel(request.getLanguageLevel());
        }
        if (request.getPhone() != null) {
            profile.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            profile.setAddress(request.getAddress());
        }
        if (request.getCity() != null) {
            profile.setCity(request.getCity());
        }
        if (request.getCountryOfResidence() != null) {
            profile.setCountryOfResidence(request.getCountryOfResidence());
        }

        return repository.save(profile);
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
