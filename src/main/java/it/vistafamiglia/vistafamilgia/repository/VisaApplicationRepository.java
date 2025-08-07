package it.vistafamiglia.vistafamilgia.repository;

import it.vistafamiglia.vistafamilgia.entity.VisaApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisaApplicationRepository extends JpaRepository<VisaApplication, Long> {
    List<VisaApplication>findByUserId(Long userId);
}
