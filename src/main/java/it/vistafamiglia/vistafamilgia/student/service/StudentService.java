package it.vistafamiglia.vistafamilgia.student.service;

import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import it.vistafamiglia.vistafamilgia.student.repository.StudentProfileRepository;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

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
     * <p>Cette méthode utilise une stratégie "upsert" : si un profil existe déjà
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
    public StudentProfile upsert(User user, LocalDate birthDate, String birthCountry, String visaSubmissionCountry) {
        StudentProfile profile = repository.findByUser(user).orElseGet(() -> StudentProfile.builder().user(user).build());
        profile.setBirthDate(birthDate);
        profile.setBirthCountry(birthCountry);
        profile.setVisaSubmissionCountry(visaSubmissionCountry);
        return repository.save(profile);
    }

}
