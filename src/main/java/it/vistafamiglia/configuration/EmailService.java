package it.vistafamiglia.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Service d'envoi d'emails.
 * Se dégrade gracieusement si SMTP_HOST n'est pas configuré dans .env :
 * les appels sont ignorés et un log d'information est émis.
 */
@Service
@Slf4j
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.base-url:http://localhost:4200}")
    private String baseUrl;

    @Value("${app.name:VisApp Famiglia}")
    private String appName;

    private boolean isEnabled() {
        return mailSender != null && !fromEmail.isBlank();
    }

    /** Email de bienvenue après inscription. */
    public void sendWelcomeEmail(String to, String firstName) {
        if (!isEnabled()) {
            log.info("SMTP non configuré — email de bienvenue non envoyé à {}", to);
            return;
        }
        String subject = "Bienvenue sur " + appName;
        String html = buildHtml(
            "Bienvenue " + firstName + " !",
            "Votre compte a été créé avec succès. Vous pouvez dès maintenant accéder à votre espace personnel.",
            "Accéder à mon espace", baseUrl + "/login"
        );
        send(to, subject, html);
    }

    /** Notification de changement de statut d'un dossier. */
    public void sendDossierStatusChange(String to, String firstName, String dossierId, String newStatus) {
        if (!isEnabled()) {
            log.info("SMTP non configuré — notification de statut non envoyée à {}", to);
            return;
        }
        String subject = appName + " — Mise à jour de votre dossier";
        String html = buildHtml(
            "Mise à jour de votre dossier",
            "Bonjour " + firstName + ",<br><br>Le statut de votre dossier a été mis à jour : <strong>" + escapeHtml(newStatus) + "</strong>.<br>Connectez-vous pour consulter les détails.",
            "Voir mon dossier", baseUrl + "/student/dashboard"
        );
        send(to, subject, html);
    }

    /** Notification d'un nouveau message reçu. */
    public void sendNewMessageNotification(String to, String firstName, String senderName) {
        if (!isEnabled()) {
            log.info("SMTP non configuré — notification de message non envoyée à {}", to);
            return;
        }
        String subject = appName + " — Nouveau message de " + senderName;
        String html = buildHtml(
            "Nouveau message",
            "Bonjour " + firstName + ",<br><br>Vous avez reçu un nouveau message de <strong>" + escapeHtml(senderName) + "</strong>.",
            "Lire le message", baseUrl + "/messaging"
        );
        send(to, subject, html);
    }

    /** Email de vérification d'adresse envoyé après l'inscription. */
    public void sendEmailVerification(String to, String firstName, String verificationToken) {
        if (!isEnabled()) {
            log.info("SMTP non configuré — email de vérification non envoyé à {}", to);
            return;
        }
        String verifyUrl = baseUrl + "/verify-email?token=" + verificationToken;
        String subject = appName + " — Vérifiez votre adresse email";
        String html = buildHtml(
            "Vérifiez votre email",
            "Bonjour " + firstName + ",<br><br>Bienvenue sur " + appName + " ! "
                + "Pour activer pleinement votre compte, veuillez confirmer votre adresse email. "
                + "Ce lien est valide pendant <strong>24 heures</strong>.<br><br>"
                + "Si vous n'avez pas créé de compte, ignorez simplement cet email.",
            "Vérifier mon email", verifyUrl
        );
        send(to, subject, html);
    }

    /**
     * Indique si le service email est actif (SMTP configuré).
     * Utilisé par EmailVerificationService pour décider entre :
     * - SMTP ON : envoyer le mail, garder emailVerified=false en attente du clic
     * - SMTP OFF : auto-marquer emailVerified=true (graceful degradation)
     */
    public boolean isAvailable() {
        return isEnabled();
    }

    /** Email de réinitialisation de mot de passe avec lien sécurisé. */
    public void sendPasswordResetEmail(String to, String firstName, String resetToken) {
        if (!isEnabled()) {
            log.info("SMTP non configuré — email de réinitialisation non envoyé à {}", to);
            return;
        }
        String resetUrl = baseUrl + "/reset-password?token=" + resetToken;
        String subject = appName + " — Réinitialisation de votre mot de passe";
        String html = buildHtml(
            "Réinitialisation du mot de passe",
            "Bonjour " + firstName + ",<br><br>Vous avez demandé la réinitialisation de votre mot de passe. Ce lien est valide pendant <strong>1 heure</strong>.<br><br>Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.",
            "Réinitialiser mon mot de passe", resetUrl
        );
        send(to, subject, html);
    }

    /** Notification de validation du certificat B2 d'un étudiant. */
    public void sendB2ValidationConfirmation(String to, String studentName) {
        if (!isEnabled()) {
            log.info("SMTP non configuré — notification B2 non envoyée à {}", to);
            return;
        }
        String html = buildHtml(
            "Votre diplôme B2 a été validé !",
            "Bonjour " + escapeHtml(studentName) + ",<br><br>🎉 Excellente nouvelle ! Votre diplôme de langue B2 a été validé avec succès.<br><br>Vous pouvez maintenant accéder à toutes les fonctionnalités de votre espace étudiant.",
            "Accéder à mon espace", baseUrl + "/student/dashboard"
        );
        send(to, appName + " — Diplôme B2 validé", html);
    }

    private void send(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.debug("Email envoyé à {} — sujet : {}", to, subject);
        } catch (Exception e) {
            // MailException (RuntimeException) et MessagingException sont tous les deux capturés
            // L'envoi d'email ne doit jamais faire échouer le flux métier principal
            log.error("Échec d'envoi d'email à {} — {} : {}", to, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    private String buildHtml(String heading, String body, String buttonText, String buttonUrl) {
        return """
            <!DOCTYPE html>
            <html lang="fr">
            <head><meta charset="UTF-8"></head>
            <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
              <div style="max-width:600px;margin:auto;background:#fff;border-radius:8px;overflow:hidden;">
                <div style="background:#2563eb;padding:24px;text-align:center;">
                  <h1 style="color:#fff;margin:0;font-size:20px;">%s</h1>
                </div>
                <div style="padding:32px;">
                  <p style="color:#374151;line-height:1.6;">%s</p>
                  <div style="text-align:center;margin:32px 0;">
                    <a href="%s" style="background:#2563eb;color:#fff;padding:12px 28px;border-radius:6px;text-decoration:none;font-weight:bold;">%s</a>
                  </div>
                  <p style="color:#9ca3af;font-size:12px;text-align:center;">
                    Cet email a été envoyé par %s. Ne répondez pas à cet email.
                  </p>
                </div>
              </div>
            </body>
            </html>
            """.formatted(escapeHtml(heading), body, buttonUrl, escapeHtml(buttonText), escapeHtml(appName));
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                   .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
