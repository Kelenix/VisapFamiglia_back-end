package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @Column(name = "type")
    //@Enumerated(EnumType.STRING)
    private DocumentType type;

    @Column(name = "fileName")
    private String fileName;

    @Column(name = "filePath")
    private String filePath;

    @Column(name = "fileHash")
    private String fileHash;
    private boolean isValidated;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "visa_application_id", nullable = false)
    private VisaApplication visaApplication;

    @ManyToOne
    private User validatedBy;

    private LocalDateTime validatedAt;
}
