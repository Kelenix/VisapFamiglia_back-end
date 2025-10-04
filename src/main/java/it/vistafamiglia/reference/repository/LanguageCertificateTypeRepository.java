package it.vistafamiglia.reference.repository;

import it.vistafamiglia.reference.entity.LanguageCertificateType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des types de certificats linguistiques.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see LanguageCertificateType
 */
@Repository
public interface LanguageCertificateTypeRepository extends JpaRepository<LanguageCertificateType, Long> {

    /**
     * Recherche tous les types de certificats actifs triés par ordre d'affichage.
     *
     * @return Liste des types de certificats actifs
     */
    @Query("SELECT l FROM LanguageCertificateType l WHERE l.active = true ORDER BY l.displayOrder ASC, l.name ASC")
    List<LanguageCertificateType> findAllActiveOrderByDisplayOrder();

    /**
     * Recherche les types de certificats par langue.
     *
     * @param language Langue à rechercher
     * @return Liste des types de certificats pour la langue
     */
    @Query("SELECT l FROM LanguageCertificateType l WHERE l.language = :language AND l.active = true ORDER BY l.displayOrder ASC, l.name ASC")
    List<LanguageCertificateType> findByLanguageAndActiveTrue(@Param("language") String language);

    /**
     * Recherche un type de certificat par son code.
     *
     * @param code Code du type de certificat
     * @return Type de certificat trouvé
     */
    Optional<LanguageCertificateType> findByCode(String code);

    /**
     * Vérifie si un type de certificat existe par son code.
     *
     * @param code Code du type de certificat
     * @return true si le type de certificat existe
     */
    boolean existsByCode(String code);
}
