package it.vistafamiglia.reference.repository;

import it.vistafamiglia.reference.entity.InstitutionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des types d'institutions.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see InstitutionType
 */
@Repository
public interface InstitutionTypeRepository extends JpaRepository<InstitutionType, Long> {

    /**
     * Recherche tous les types d'institutions actifs triés par ordre d'affichage.
     *
     * @return Liste des types d'institutions actifs
     */
    @Query("SELECT i FROM InstitutionType i WHERE i.active = true ORDER BY i.displayOrder ASC, i.name ASC")
    List<InstitutionType> findAllActiveOrderByDisplayOrder();

    /**
     * Recherche un type d'institution par son code.
     *
     * @param code Code du type d'institution
     * @return Type d'institution trouvé
     */
    Optional<InstitutionType> findByCode(String code);

    /**
     * Vérifie si un type d'institution existe par son code.
     *
     * @param code Code du type d'institution
     * @return true si le type d'institution existe
     */
    boolean existsByCode(String code);
}
