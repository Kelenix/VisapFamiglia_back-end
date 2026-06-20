package it.vistafamiglia.premium.repository;

import it.vistafamiglia.premium.entity.PremiumPack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PremiumPackRepository extends JpaRepository<PremiumPack, UUID> {

    /** Packs actifs tries par ordre d'affichage (page publique). */
    List<PremiumPack> findByActiveTrueOrderBySortOrderAsc();

    /** Tous les packs tries par ordre (admin). */
    List<PremiumPack> findAllByOrderBySortOrderAsc();
}
