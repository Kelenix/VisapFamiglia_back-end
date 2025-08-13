package it.vistafamiglia.vistafamilgia.user.service;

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
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail déjà enregistré");
        }
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .roles(roles == null || roles.isEmpty() ? Set.of(RoleName.ROLE_ETUDIANT) : roles)
                .build();
        return userRepository.save(user);
    }
}
