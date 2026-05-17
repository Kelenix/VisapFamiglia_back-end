package it.vistafamiglia.dossier.repository;

import it.vistafamiglia.dossier.entity.DossierStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DossierStatusHistoryRepository extends JpaRepository<DossierStatusHistory, UUID> {

    @Query("SELECT h FROM DossierStatusHistory h " +
           "LEFT JOIN FETCH h.changedBy " +
           "WHERE h.dossier.id = :dossierId " +
           "ORDER BY h.changedAt ASC")
    List<DossierStatusHistory> findByDossierIdOrderByChangedAtAsc(@Param("dossierId") UUID dossierId);
}
