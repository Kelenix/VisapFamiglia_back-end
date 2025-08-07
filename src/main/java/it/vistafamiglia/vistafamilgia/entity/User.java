package it.vistafamiglia.vistafamilgia.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "utilisateurs")
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(unique = true)
    private String username;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(name = "firstName")
    private String firstName;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(name = "lastName")
    private String lastName;

    @NotBlank
    @Size(max = 100)
    @Email
    @Column(unique = true)
    private String email;

    @Column(nullable = false)
    private Boolean emailVerified = false;

    @Size(max = 20)
    private String phoneNumber;

    @NotBlank
    @Size(min = 8, max = 120)
    @JsonIgnore
    private String password;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Size(min = 10, max = 10)
    @Column(name = "birthDate")
    private LocalDate birthDate;

    @Column(name = "profileType")
    @Enumerated(EnumType.STRING)
    private ProfileType profileType;

    @Column(name = "isVerified")
    private boolean isVerified;

    @Column(name = "isPremium")
    private boolean isPremium;

    @Column(name = "roles")
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
