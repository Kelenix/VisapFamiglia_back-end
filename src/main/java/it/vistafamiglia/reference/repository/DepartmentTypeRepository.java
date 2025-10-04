package it.vistafamiglia.reference.repository;

import it.vistafamiglia.reference.entity.DepartmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des types de départements.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see DepartmentType
 */
@Repository
public interface DepartmentTypeRepository extends JpaRepository<DepartmentType, Long> {

    /**
     * Recherche tous les types de départements actifs triés par ordre d'affichage.
     *
     * @return Liste des types de départements actifs
     */
    @Query("SELECT d FROM DepartmentType d WHERE d.active = true ORDER BY d.displayOrder ASC, d.name ASC")
    List<DepartmentType> findAllActiveOrderByDisplayOrder();

    /**
     * Recherche un type de département par son code.
     *
     * @param code Code du type de département
     * @return Type de département trouvé
     */
    Optional<DepartmentType> findByCode(String code);

    /**
     * Vérifie si un type de département existe par son code.
     *
     * @param code Code du type de département
     * @return true si le type de département existe
     */
    boolean existsByCode(String code);
}
