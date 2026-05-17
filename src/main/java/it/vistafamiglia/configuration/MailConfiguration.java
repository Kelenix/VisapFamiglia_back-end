package it.vistafamiglia.configuration;

/**
 * La configuration SMTP est gérée automatiquement par Spring Boot via spring.mail.* dans application.yaml.
 * Les credentials sont injectés depuis les variables d'environnement (fichier .env).
 * Si SMTP_HOST est vide, aucun JavaMailSender n'est créé et les emails sont ignorés.
 */
public class MailConfiguration {
}
