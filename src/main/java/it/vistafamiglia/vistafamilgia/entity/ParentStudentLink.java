package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

public class ParentStudentLink {

    private Long id;

    @ManyToOne
    private User parent;

    @ManyToOne
    private User student;

    @Column(name = "profileType")
    @Enumerated(EnumType.STRING)
    private String status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @CreationTimestamp
    private LocalDateTime activatedAt;

    private LocalDateTime revokedAt;
}
