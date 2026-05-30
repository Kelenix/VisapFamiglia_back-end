package it.vistafamiglia.messaging.service;

import it.vistafamiglia.auth.service.SecretCodeGenerator;
import it.vistafamiglia.messaging.entity.MessagingActivationCode;
import it.vistafamiglia.messaging.repository.MessagingActivationCodeRepository;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service pour gérer les codes d'activation de la messagerie
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessagingActivationService {
    
    private final MessagingActivationCodeRepository activationCodeRepository;
    private final UserRepository userRepository;
    private final SecretCodeGenerator secretCodeGenerator;
    
    /**
     * Génère un code d'activation pour un étudiant
     * 
     * @param studentId L'ID de l'étudiant
     * @param admin L'administrateur qui génère le code
     * @return Le code d'activation généré
     */
    @Transactional
    public MessagingActivationCode generateActivationCode(UUID studentId, User admin) {
        log.info("Génération d'un code d'activation pour l'étudiant {} par l'admin {}", studentId, admin.getEmail());
        
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé"));
        
        // Vérifier que l'utilisateur est bien un étudiant
        if (!student.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
            throw new IllegalArgumentException("L'utilisateur n'est pas un étudiant");
        }
        
        // Vérifier que l'étudiant n'a pas déjà la messagerie activée
        if (Boolean.TRUE.equals(student.getMessagingActivated())) {
            throw new IllegalArgumentException("La messagerie est déjà activée pour cet étudiant");
        }
        
        // Générer un code unique
        String activationCode = secretCodeGenerator.generateSecretCodeWithPrefix("MSG");
        
        // Vérifier l'unicité du code
        while (activationCodeRepository.existsUnusedByCode(activationCode)) {
            activationCode = secretCodeGenerator.generateSecretCodeWithPrefix("MSG");
        }
        
        // Créer le code d'activation
        MessagingActivationCode code = MessagingActivationCode.builder()
                .activationCode(activationCode)
                .student(student)
                .admin(admin)
                .used(false)
                .createdAt(Instant.now())
                .build();
        
        code = activationCodeRepository.save(code);
        log.info("Code d'activation {} généré pour l'étudiant {}", activationCode, student.getEmail());
        
        return code;
    }
    
    /**
     * Valide et active le code d'activation pour un étudiant
     * 
     * @param activationCode Le code d'activation à valider
     * @param student L'étudiant qui valide le code
     * @return true si le code est valide et a été activé
     */
    @Transactional
    public boolean validateAndActivateCode(String activationCode, User student) {
        log.info("Validation du code d'activation {} pour l'étudiant {}", activationCode, student.getEmail());
        
        // Trouver le code
        MessagingActivationCode code = activationCodeRepository.findByActivationCode(activationCode)
                .orElseThrow(() -> new IllegalArgumentException("Code d'activation invalide"));
        
        // Vérifier que le code n'a pas déjà été utilisé
        if (Boolean.TRUE.equals(code.getUsed())) {
            throw new IllegalArgumentException("Ce code d'activation a déjà été utilisé");
        }
        
        // Vérifier que le code appartient à cet étudiant
        if (!code.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("Ce code d'activation ne vous appartient pas");
        }
        
        // Activer le code et la messagerie pour l'étudiant
        code.setUsed(true);
        code.setUsedAt(Instant.now());
        activationCodeRepository.save(code);
        
        // Activer la messagerie pour l'étudiant
        student.setMessagingActivated(true);
        userRepository.save(student);
        
        log.info("Code d'activation {} validé et messagerie activée pour l'étudiant {}", activationCode, student.getEmail());
        
        return true;
    }
    
    /**
     * Récupère tous les codes d'activation pour un étudiant
     * 
     * @param studentId L'ID de l'étudiant
     * @return Liste des codes d'activation
     */
    @Transactional(readOnly = true)
    public List<MessagingActivationCode> getActivationCodesForStudent(UUID studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé"));
        
        return activationCodeRepository.findByStudentOrderByCreatedAtDesc(student);
    }
    
    /**
     * Vérifie si un étudiant a la messagerie activée
     * 
     * @param studentId L'ID de l'étudiant
     * @return true si la messagerie est activée
     */
    @Transactional(readOnly = true)
    public boolean isMessagingActivated(UUID studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé"));
        
        return Boolean.TRUE.equals(student.getMessagingActivated());
    }
    
    /**
     * Récupère le statut de la messagerie pour un étudiant — vue ÉTUDIANT.
     * Ne retourne JAMAIS le code d'activation lui-même ; l'étudiant doit le recevoir
     * par un autre canal (admin lui communique de vive voix / par email externe).
     *
     * @param studentId L'ID de l'étudiant
     * @return Map contenant uniquement le statut d'activation et la présence d'un code (booléen)
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getMessagingStatus(UUID studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé"));

        Map<String, Object> status = new HashMap<>();
        status.put("activated", Boolean.TRUE.equals(student.getMessagingActivated()));

        // Vérifier s'il existe un code non utilisé (sans révéler le code lui-même)
        Optional<MessagingActivationCode> unusedCode = activationCodeRepository.findUnusedByStudent(student);
        status.put("hasUnusedCode", unusedCode.isPresent());
        // Le code lui-même n'est PAS renvoyé à l'étudiant (sécurité).

        return status;
    }
}

