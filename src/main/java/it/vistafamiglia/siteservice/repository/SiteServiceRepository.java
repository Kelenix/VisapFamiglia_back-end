package it.vistafamiglia.siteservice.repository;

import it.vistafamiglia.siteservice.entity.SiteService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SiteServiceRepository extends JpaRepository<SiteService, UUID> {
    List<SiteService> findByActiveTrueOrderBySortOrderAsc();
    List<SiteService> findAllByOrderBySortOrderAsc();
}
