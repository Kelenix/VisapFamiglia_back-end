package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;

@Entity
public class VisaApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private User student;

    @OneToOne
    private Document languageCert;

    @OneToOne
    private Document admissionDoc;

    @Enumerated(EnumType.STRING)
    private VisaStatus status;

    @ManyToOne
    private User updatedBy;
}
