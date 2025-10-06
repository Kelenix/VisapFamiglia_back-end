package it.vistafamiglia.configuration;

import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service qui hache automatiquement les mots de passe en clair
 * au démarrage de l'application
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PasswordUpdateListener implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Vérification des mots de passe non hachés...");
        
        // Trouve tous les utilisateurs avec des mots de passe non hachés
        List<User> usersWithPlainPasswords = userRepository.findAll().stream()
                .filter(user -> user.getPasswordHash() != null && !user.getPasswordHash().startsWith("$2a$"))
                .toList();
        
        if (!usersWithPlainPasswords.isEmpty()) {
            log.info("Trouvé {} utilisateur(s) avec des mots de passe non hachés", usersWithPlainPasswords.size());
            
            for (User user : usersWithPlainPasswords) {
                log.info("Hachage du mot de passe pour l'utilisateur: {}", user.getEmail());
                
                // Hache le mot de passe et le sauvegarder
                String hashedPassword = passwordEncoder.encode(user.getPasswordHash());
                user.setPasswordHash(hashedPassword);
                userRepository.save(user);
                
                log.info("Mot de passe haché avec succès pour l'utilisateur: {}", user.getEmail());
            }
        } else {
            log.info("Aucun mot de passe non haché trouvé");
        }
    }
}
