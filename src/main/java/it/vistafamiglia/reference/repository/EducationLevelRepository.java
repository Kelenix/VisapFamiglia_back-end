package it.vistafamiglia.reference.repository;

import it.vistafamiglia.reference.entity.EducationLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des niveaux d'éducation.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see EducationLevel
 */
@Repository
public interface EducationLevelRepository extends JpaRepository<EducationLevel, Long> {

    /**
     * Recherche tous les niveaux d'éducation actifs triés par ordre hiérarchique.
     *
     * @return Liste des niveaux d'éducation actifs
     */
    @Query("SELECT e FROM EducationLevel e WHERE e.active = true ORDER BY e.levelOrder ASC, e.name ASC")
    List<EducationLevel> findAllActiveOrderByLevelOrder();

    /**
     * Recherche un niveau d'éducation par son code.
     *
     * @param code Code du niveau d'éducation
     * @return Niveau d'éducation trouvé
     */
    Optional<EducationLevel> findByCode(String code);

    /**
     * Vérifie si un niveau d'éducation existe par son code.
     *
     * @param code Code du niveau d'éducation
     * @return true si le niveau d'éducation existe
     */
    boolean existsByCode(String code);
}
