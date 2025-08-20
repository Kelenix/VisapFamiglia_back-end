package it.vistafamiglia.vistafamilgia.student.entity;

import it.vistafamiglia.vistafamilgia.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.ConnectionBuilder;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "student_profile")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @OneToOne(optional = false)
    private User user;

    private LocalDate birthDate;
    private String birthCountry;
    private String visaSubmissionCountry;



    public boolean isMinor() {
        if (birthDate == null) return false;
        return java.time.Period.between(birthDate, java.time.LocalDate.now()).getYears() < 18;
    }
}


