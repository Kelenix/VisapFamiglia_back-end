package it.vistafamiglia.exam.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Demande d'assistance pour les examens (TOLC, L2, IELTS/TOEFL, Suivi Agent).
 * Formulaire public accessible depuis la page VisApp TOLCs.
 */
@Entity
@Table(name = "exam_assistance_requests", indexes = {
    @Index(name = "idx_exam_req_status", columnList = "status"),
    @Index(name = "idx_exam_req_exam_type", columnList = "exam_type"),
    @Index(name = "idx_exam_req_created", columnList = "created_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamAssistanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /** Nom complet du demandeur. */
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    /** Email du demandeur. */
    @Column(name = "email", nullable = false, length = 200)
    private String email;

    /** Numero WhatsApp du demandeur. */
    @Column(name = "whatsapp_number", nullable = false, length = 30)
    private String whatsappNumber;

    /** Pays de residence. */
    @Column(name = "country_of_residence", nullable = false, length = 100)
    private String countryOfResidence;

    /** Type d'examen: TOLC, L2_ITALIAN, IELTS_TOEFL, AGENT_FOLLOWUP */
    @Column(name = "exam_type", nullable = false, length = 30)
    private String examType;

    /** Intitule exact de l'examen. */
    @Column(name = "exam_title", nullable = false, length = 300)
    private String examTitle;

    /** Message libre. */
    @Column(name = "message", length = 2000)
    private String message;

    /** Statut: PENDING, IN_PROGRESS, COMPLETED, CANCELLED */
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    /** Note de l'admin (visible seulement en back-office). */
    @Column(name = "admin_note", length = 1000)
    private String adminNote;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;
}
