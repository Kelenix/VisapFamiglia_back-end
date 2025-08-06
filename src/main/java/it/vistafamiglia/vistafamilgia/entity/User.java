package it.vistafamiglia.vistafamilgia.entity;

import it.vistafamiglia.vistafamilgia.util.ProfileType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.Set;

@Entity
@Data
@Table(name = "utilisateurs")
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 20)
    @Column(name = "firstName")
    private String firstName;

    @NotBlank
    @Size(min = 3, max = 20)
    @Column(name = "lastName")
    private String lastName;

    @NotBlank
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @NotBlank
    @Size(min = 8, max = 20)
    @Column(name = "password")
    private String password;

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
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;
}
