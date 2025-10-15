package it.vistafamiglia.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// Imports désactivés temporairement
// import org.springframework.mail.javamail.JavaMailSender;
// import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;
import lombok.extern.slf4j.Slf4j;

/**
 * Configuration pour l'envoi d'e-mails
 */
// Configuration désactivée temporairement
// @Configuration
@Slf4j
public class MailConfiguration {

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String host;

    @Value("${spring.mail.port:587}")
    private int port;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    // Bean désactivé temporairement
    // @Bean
    public Object javaMailSender() {
        // Configuration désactivée temporairement
        log.info("Configuration e-mail désactivée temporairement");
        return null;
        /*
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        // Configuration de base
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);
        
        // Configuration des propriétés SMTP
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "3000");
        props.put("mail.smtp.writetimeout", "5000");
        
        return mailSender;
        */
    }
}
