package it.vistafamiglia.configuration.repository;

import it.vistafamiglia.configuration.entity.SiteConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SiteConfigRepository extends JpaRepository<SiteConfig, String> {
    List<SiteConfig> findByKeyStartingWith(String prefix);
}
