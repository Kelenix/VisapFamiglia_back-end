package it.vistafamiglia.parent.service;

import it.vistafamiglia.parent.entity.ParentProfile;
import it.vistafamiglia.parent.repository.ParentProfileRepository;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service pour la gestion des profils parent.
 *
 * <p>Ce service gère toutes les opérations liées aux profils parent :
 * - Création de profils parent
 * - Mise à jour des informations
 * - Récupération des profils
 * - Gestion des liens parent-enfant</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
public class ParentProfileService {

    private final ParentProfileRepository parentProfileRepository;

    /**
     * Crée un profil parent pour un utilisateur.
     *
     * @param user L'utilisateur parent
     * @param firstName Prénom du parent
     * @param lastName Nom de famille du parent
     * @param phone Numéro de téléphone
     * @param relationshipWithStudent Relation avec l'étudiant
     * @return Le profil parent créé
     */
    @Transactional
    public ParentProfile createProfile(User user, String firstName, String lastName, 
                                     String phone, String relationshipWithStudent) {
        ParentProfile profile = ParentProfile.builder()
                .user(user)
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .relationshipWithStudent(relationshipWithStudent)
                .preferredLanguage("fr")
                .isActive(true)
                .build();
        
        return parentProfileRepository.save(profile);
    }

    /**
     * Récupère le profil parent d'un utilisateur.
     *
     * @param user L'utilisateur parent
     * @return Le profil parent s'il existe
     */
    @Transactional(readOnly = true)
    public Optional<ParentProfile> getProfile(User user) {
        return parentProfileRepository.findByUser(user);
    }

    /**
     * Met à jour le profil parent.
     *
     * @param profile Le profil à mettre à jour
     * @return Le profil mis à jour
     */
    @Transactional
    public ParentProfile updateProfile(ParentProfile profile) {
        return parentProfileRepository.save(profile);
    }

    /**
     * Vérifie si un utilisateur a un profil parent.
     *
     * @param user L'utilisateur à vérifier
     * @return true si le profil existe
     */
    @Transactional(readOnly = true)
    public boolean hasProfile(User user) {
        return parentProfileRepository.existsByUser(user);
    }
}
