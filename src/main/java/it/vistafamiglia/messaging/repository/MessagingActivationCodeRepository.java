package it.vistafamiglia.messaging.repository;

import it.vistafamiglia.messaging.entity.MessagingActivationCode;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MessagingActivationCodeRepository extends JpaRepository<MessagingActivationCode, UUID> {
    
    /**
     * Trouve un code d'activation par son code
     */
    Optional<MessagingActivationCode> findByActivationCode(String activationCode);
    
    /**
     * Trouve tous les codes d'activation pour un étudiant
     */
    List<MessagingActivationCode> findByStudentOrderByCreatedAtDesc(User student);
    
    /**
     * Trouve tous les codes d'activation générés par un administrateur
     */
    @Query("SELECT mac FROM MessagingActivationCode mac WHERE mac.admin = :admin")
    List<MessagingActivationCode> findByAdmin(@Param("admin") User admin);
    
    /**
     * Trouve le code d'activation non utilisé pour un étudiant
     */
    @Query("SELECT mac FROM MessagingActivationCode mac WHERE mac.student = :student AND mac.used = false ORDER BY mac.createdAt DESC")
    Optional<MessagingActivationCode> findUnusedByStudent(@Param("student") User student);
    
    /**
     * Vérifie si un code existe et n'est pas utilisé
     */
    @Query("SELECT COUNT(mac) > 0 FROM MessagingActivationCode mac WHERE mac.activationCode = :code AND mac.used = false")
    boolean existsUnusedByCode(@Param("code") String code);
}

