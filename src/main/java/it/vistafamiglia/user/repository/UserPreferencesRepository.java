package it.vistafamiglia.user.repository;

import it.vistafamiglia.user.entity.UserPreferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour les préférences utilisateur.
 */
@Repository
public interface UserPreferencesRepository extends JpaRepository<UserPreferences, UUID> {

    /** Récupère les préférences d'un utilisateur par son identifiant. */
    Optional<UserPreferences> findByUserId(UUID userId);
}
