package it.vistafamiglia.vistafamilgia.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDate dateOfBirth;

    private String nationality;

    private String placeOfBirth;

    private String address;

    private String city;

    private String country;

    private String profilePicture;

    // Donné spécifique a lìetudiant
    private String currentEducationLevel;

    private String desiredUniversity;

    private String desiredProgram;

    private String languageLevel; // A1, A2, B1, B2, C1, C2

    private Boolean hasLanguageCertification = false;

    private String languageCertificationType;

    // // Donné spécifique aux parents/guarants
    private String occupation;

    private String employer;

    private String monthlyIncome;

    // // Donné spécifique aux structures
    private String organizationType; // BANK, UNIVERSITY, INSURANCE, etc.

    private String organizationName;

    private String licenseNumber;

    private String contactPerson;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
