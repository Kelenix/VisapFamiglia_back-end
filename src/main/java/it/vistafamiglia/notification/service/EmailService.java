package it.vistafamiglia.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
// Imports désactivés temporairement
// import org.springframework.mail.SimpleMailMessage;
// import org.springframework.mail.javamail.JavaMailSender;
// import org.springframework.stereotype.Service;

/**
 * Service pour l'envoi d'e-mails de notification
 */
// Service désactivé temporairement
// @Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    // private final JavaMailSender mailSender; // Désactivé temporairement

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.name:VisApp Famiglia}")
    private String appName;

    /**
     * Envoie un e-mail de confirmation de validation B2 à un étudiant
     *
     * @param studentEmail L'adresse e-mail de l'étudiant
     * @param studentName Le nom de l'étudiant
     */
    public void sendB2ValidationConfirmation(String studentEmail, String studentName) {
        // Fonctionnalité désactivée temporairement
        log.info("E-mail de confirmation B2 désactivé pour: {}", studentEmail);
        /*
        try {
            // Vérifier si la configuration e-mail est disponible
            if (fromEmail == null || fromEmail.trim().isEmpty()) {
                log.warn("Configuration e-mail non disponible. E-mail non envoyé à: {}", studentEmail);
                return;
            }
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(studentEmail);
            message.setSubject("🎓 Votre diplôme B2 a été validé - " + appName);
            
            String emailContent = buildB2ValidationEmailContent(studentName);
            message.setText(emailContent);
            
            mailSender.send(message);
            
            log.info("E-mail de confirmation B2 envoyé avec succès à: {}", studentEmail);
            
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'e-mail de confirmation B2 à: {}", studentEmail, e);
            throw new RuntimeException("Impossible d'envoyer l'e-mail de confirmation", e);
        }
        */
    }

    /**
     * Construit le contenu de l'e-mail de confirmation B2
     */
    private String buildB2ValidationEmailContent(String studentName) {
        return String.format("""
            Bonjour %s,
            
            🎉 Excellente nouvelle ! Votre diplôme de langue B2 a été validé avec succès.
            
            Votre compte VisApp Famiglia est maintenant prêt et vous pouvez accéder à toutes les fonctionnalités :
            
            ✅ Validation de votre diplôme B2 terminée
            ✅ Accès complet à votre tableau de bord étudiant
            ✅ Possibilité de créer et gérer vos dossiers de visa
            ✅ Accès à l'accompagnement personnalisé
            
            Vous pouvez maintenant vous connecter à votre compte et commencer à préparer votre dossier de visa.
            
            Si vous avez des questions, n'hésitez pas à contacter notre équipe d'assistance.
            
            Cordialement,
            L'équipe %s
            
            ---
            Cet e-mail a été envoyé automatiquement, merci de ne pas y répondre.
            """, studentName, appName);
    }
}
