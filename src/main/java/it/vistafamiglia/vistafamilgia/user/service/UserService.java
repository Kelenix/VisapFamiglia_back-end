package it.vistafamiglia.vistafamilgia.user.service;

import it.vistafamiglia.vistafamilgia.auth.dto.StudentRegisterRequest;
import it.vistafamiglia.vistafamilgia.user.entity.RoleName;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import it.vistafamiglia.vistafamilgia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)//username
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }

    @Transactional
    public User register(String email, String rawPassword, Set<RoleName> roles) {
        return register(email, rawPassword, "Prénom", "Nom", roles);
    }

    @Transactional
    public User register(String email, String rawPassword, String firstName, String lastName, Set<RoleName> roles) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }
        User user = User.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .roles(roles == null || roles.isEmpty() ? Set.of(RoleName.ROLE_ETUDIANT) : roles)
                .build();
        return userRepository.save(user);
    }

    @Transactional
    public User registerStudent(String email, String rawPassword, String firstName, String lastName,
                                java.time.LocalDate birthDate, String birthCountry, String visaDepositCountry,
                                String currentStudyLevel, String preferredLanguage,
                                StudentRegisterRequest.LanguageCertificateRequest languageCert) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }

        // Créer l'utilisateur
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .firstName(firstName)
                .lastName(lastName)
                .roles(Set.of(RoleName.ROLE_ETUDIANT))
                .preferredLocale(preferredLanguage)
                .build();
        user = userRepository.save(user);

        // TODO: A Implémenter: la création du profil étudiant et du dossier plus tard
        // Pour l'instant, on ne fait que créer l'utilisateur
        return user;
    }

    @Transactional
    public User registerParent(String email, String rawPassword, String firstName, String lastName,
                               String phone, String relationshipWithStudent, String studentEmail) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }

        // Créer l'utilisateur parent
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .roles(Set.of(RoleName.ROLE_PARENT))
                .build();
        user = userRepository.save(user);

        // TODO: Créer le profil parent et le lien avec l'étudiant
        // Cette logique sera implémentée plus tard

        return user;
    }
}
