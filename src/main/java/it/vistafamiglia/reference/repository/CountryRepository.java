package it.vistafamiglia.reference.repository;

import it.vistafamiglia.reference.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des pays.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see Country
 */
@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

    /**
     * Recherche tous les pays actifs triés par ordre d'affichage.
     *
     * @return Liste des pays actifs
     */
    @Query("SELECT c FROM Country c WHERE c.active = true ORDER BY c.displayOrder ASC, c.name ASC")
    List<Country> findAllActiveOrderByDisplayOrder();

    /**
     * Recherche les pays par région.
     *
     * @param region Région à rechercher
     * @return Liste des pays de la région
     */
    @Query("SELECT c FROM Country c WHERE c.region = :region AND c.active = true ORDER BY c.displayOrder ASC, c.name ASC")
    List<Country> findByRegionAndActiveTrue(@Param("region") String region);

    /**
     * Recherche un pays par son code ISO.
     *
     * @param code Code ISO du pays
     * @return Pays trouvé
     */
    Optional<Country> findByCode(String code);

    /**
     * Vérifie si un pays existe par son code.
     *
     * @param code Code ISO du pays
     * @return true si le pays existe
     */
    boolean existsByCode(String code);
}
