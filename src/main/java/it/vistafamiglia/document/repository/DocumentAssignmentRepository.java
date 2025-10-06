package it.vistafamiglia.document.repository;

import it.vistafamiglia.document.entity.DocumentAssignment;
import it.vistafamiglia.dossier.entity.VisaDossier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour la gestion des assignations de documents aux dossiers.
 *
 * <p>Ce repository fournit des méthodes pour gérer les relations entre
 * les documents et les dossiers de visa via la table de liaison
 * document_assignments.</p>
 *
 * @author Vistafamiglia
 * @since 2025
 * @see DocumentAssignment
 * @see VisaDossier
 */
@Repository
public interface DocumentAssignmentRepository extends JpaRepository<DocumentAssignment, Long> {

    /**
     * Trouve toutes les assignations pour un dossier spécifique.
     *
     * @param dossierId L'ID du dossier
     * @return Liste des assignations pour le dossier
     */
    @Query(value = "SELECT da.* FROM document_assignments da WHERE da.dossier_id = ?1", nativeQuery = true)
    List<DocumentAssignment> findByDossier_Id(Long dossierId);

    /**
     * Trouve toutes les assignations pour un dossier.
     *
     * @param dossier Le dossier
     * @return Liste des assignations pour le dossier
     */
    @Query("SELECT da FROM DocumentAssignment da WHERE da.dossier = :dossier")
    List<DocumentAssignment> findByDossier(VisaDossier dossier);

    /**
     * Trouve toutes les assignations pour un document spécifique.
     *
     * @param documentId L'ID du document
     * @return Liste des assignations pour le document
     */
    @Query("SELECT da FROM DocumentAssignment da WHERE da.document.id = :documentId")
    List<DocumentAssignment> findByDocumentId(Long documentId);

    /**
     * Trouve une assignation spécifique par document et dossier.
     *
     * @param documentId L'ID du document
     * @param dossierId L'ID du dossier
     * @return L'assignation trouvée ou null
     */
    @Query("SELECT da FROM DocumentAssignment da WHERE da.document.id = :documentId AND da.dossier.id = :dossierId")
    DocumentAssignment findByDocumentIdAndDossierId(Long documentId, Long dossierId);

    /**
     * Supprime toutes les assignations pour un dossier.
     *
     * @param dossierId L'ID du dossier
     */
    @Modifying
    @Query(value = "DELETE FROM document_assignments WHERE dossier_id = ?1", nativeQuery = true)
    void deleteByDossier_Id(Long dossierId);

    /**
     * Supprime toutes les assignations pour un document.
     *
     * @param documentId L'ID du document
     */
    @Query("DELETE FROM DocumentAssignment da WHERE da.document.id = :documentId")
    void deleteByDocumentId(Long documentId);
}
