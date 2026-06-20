package it.vistafamiglia.exam.repository;

import it.vistafamiglia.exam.entity.ExamAssistanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExamAssistanceRequestRepository extends JpaRepository<ExamAssistanceRequest, UUID> {

    List<ExamAssistanceRequest> findAllByOrderByCreatedAtDesc();

    List<ExamAssistanceRequest> findByStatusOrderByCreatedAtDesc(String status);

    List<ExamAssistanceRequest> findByExamTypeOrderByCreatedAtDesc(String examType);

    long countByStatus(String status);
}
