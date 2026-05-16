package it.vistafamiglia.parent.repository;

import it.vistafamiglia.parent.entity.ParentProfile;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour l'accès aux données des profils parent.
 *
 * <p>Cette interface étend JpaRepository pour fournir des méthodes CRUD
 * standard pour l'entité ParentProfile. Elle inclut des méthodes spécialisées
 * pour rechercher des profils par utilisateur et vérifier l'existence.</p>
 *
 * <p>Utilise Spring Data JPA pour générer automatiquement les implémentations
 * des méthodes de requête basées sur les conventions de nommage.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface ParentProfileRepository extends JpaRepository<ParentProfile, UUID> {

    /**
     * Recherche le profil parent d'un utilisateur spécifique.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT pp FROM ParentProfile pp WHERE pp.user = ?1}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Récupérer le profil parent d'un utilisateur connecté</li>
     *   <li>Vérifier l'existence d'un profil parent</li>
     *   <li>Gérer les mises à jour de profil</li>
     *   <li>Supporter les fonctionnalités de tableau de bord parent</li>
     * </ul></p>
     *
     * @param user L'utilisateur pour lequel rechercher le profil parent
     * @return Le profil parent de l'utilisateur s'il existe, Optional.empty() sinon
     */
    Optional<ParentProfile> findByUser(User user);

    /**
     * Vérifie l'existence d'un profil parent pour un utilisateur.
     *
     * <p>Cette méthode génère automatiquement une requête JPQL équivalente à :
     * {@code SELECT EXISTS(SELECT 1 FROM ParentProfile pp WHERE pp.user = ?1)}</p>
     *
     * <p>La méthode est utilisée pour :
     * <ul>
     *   <li>Valider qu'un utilisateur a un profil parent complet</li>
     *   <li>Prévenir la création de profils en double</li>
     *   <li>Gérer les workflows d'onboarding</li>
     *   <li>Supporter les fonctionnalités de validation</li>
     * </ul></p>
     *
     * @param user L'utilisateur pour lequel vérifier l'existence du profil
     * @return true si un profil parent existe pour l'utilisateur, false sinon
     */
    boolean existsByUser(User user);
}
