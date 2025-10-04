package it.vistafamiglia.reference.repository;

import it.vistafamiglia.reference.entity.RelationshipType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des types de relations.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see RelationshipType
 */
@Repository
public interface RelationshipTypeRepository extends JpaRepository<RelationshipType, Long> {

    /**
     * Recherche tous les types de relations actifs triés par ordre d'affichage.
     *
     * @return Liste des types de relations actifs
     */
    @Query("SELECT r FROM RelationshipType r WHERE r.active = true ORDER BY r.displayOrder ASC, r.name ASC")
    List<RelationshipType> findAllActiveOrderByDisplayOrder();

    /**
     * Recherche les types de relations par catégorie.
     *
     * @param category Catégorie à rechercher
     * @return Liste des types de relations pour la catégorie
     */
    @Query("SELECT r FROM RelationshipType r WHERE r.category = :category AND r.active = true ORDER BY r.displayOrder ASC, r.name ASC")
    List<RelationshipType> findByCategoryAndActiveTrue(@Param("category") String category);

    /**
     * Recherche un type de relation par son code.
     *
     * @param code Code du type de relation
     * @return Type de relation trouvé
     */
    Optional<RelationshipType> findByCode(String code);

    /**
     * Vérifie si un type de relation existe par son code.
     *
     * @param code Code du type de relation
     * @return true si le type de relation existe
     */
    boolean existsByCode(String code);
}
