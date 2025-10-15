package it.vistafamiglia.auth.service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.Random;

/**
 * Service pour générer des codes secrets sécurisés pour les agents
 */
@Service
public class SecretCodeGenerator {
    
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;
    private final Random random = new SecureRandom();
    
    /**
     * Génère un code secret unique de 8 caractères
     * 
     * @return Code secret alphanumérique majuscule
     */
    public String generateSecretCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        
        return code.toString();
    }
    
    /**
     * Génère un code secret avec un préfixe personnalisé
     * 
     * @param prefix Préfixe à ajouter au code (ex: "AGENT")
     * @return Code secret avec préfixe
     */
    public String generateSecretCodeWithPrefix(String prefix) {
        return prefix + "-" + generateSecretCode();
    }
}
