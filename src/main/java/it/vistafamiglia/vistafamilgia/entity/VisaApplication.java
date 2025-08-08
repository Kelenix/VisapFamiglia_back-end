package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "visa_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisaApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @OneToMany(mappedBy = "visaApplication", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents = new ArrayList<>();

    //@OneToOne
    //private Document admissionDoc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisaApplicationStatus status = VisaApplicationStatus.BROUILLON;

    private String desiredUniversity;

    private String desiredProgram;

    private String anneeAcademique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    private String notes;

    private String agentComments;

    private Double completionPercentage = 0.0;

    @ManyToOne
    private User updatedBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime submittedAt;

    private LocalDateTime approvedAt;
}
