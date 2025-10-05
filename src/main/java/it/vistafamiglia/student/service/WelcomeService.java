package it.vistafamiglia.student.service;

import it.vistafamiglia.student.dto.WelcomeMessageDto;
import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * Service de génération des messages d'accueil personnalisés pour les étudiants.
 *
 * <p>Ce service génère des messages d'accueil multilingues et personnalisés
 * pour les étudiants, avec des animations aléatoires et des invitations
 * spéciales pour les parents. Il gère également les cas spéciaux des étudiants mineurs.</p>
 *
 * <p>Le service supporte trois langues principales : français, anglais et italien,
 * et utilise un générateur de nombres aléatoires pour varier les animations
 * et les messages d'accueil.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */

@Service
@RequiredArgsConstructor
public class WelcomeService {

    /** Service de gestion des profils étudiants */
    private final StudentService studentService;

    /** Générateur de nombres aléatoires pour les sélections aléatoires */
    private final Random random = new Random();

    // Messages d'accueil en différentes langues
    /** Messages d'accueil en français */
    private static final List<String> FRENCH_WELCOMES = List.of(
            "Bienvenue sur Visapp Famiglia",
            "Ravi de vous accueillir sur Visapp Famiglia",
            "Heureux de vous compter parmi nous sur Visapp Famiglia"
    );

    /** Messages d'accueil en anglais */
    private static final List<String> ENGLISH_WELCOMES = List.of(
            "Welcome to VisApp Famiglia",
            "Glad to welcome you to VisApp Famiglia",
            "Happy to have you with us on VisApp Famiglia"
    );

    /** Messages d'accueil en italien */
    private static final List<String> ITALIAN_WELCOMES = List.of(
            "Benvenuto su VisApp Famiglia",
            "Felice di accoglierti su VisApp Famiglia",
            "Contento di averti con noi su VisApp Famiglia"
    );

    // Animations disponibles
    /** Types d'animations CSS disponibles pour l'interface utilisateur */
    private static final List<String> ANIMATIONS = List.of(
       "fadeIn", "slideIn", "bounceIn", "zoomIn", "flipInX", "rotateIn"
    );

    // Messages d'invitation pour les parents
    /** Messages d'invitation pour encourager les étudiants à inviter leurs parents */
    private static final List<String> PARENT_INVITATIONS = List.of(
            "N'oubliez pas d'inviter vos parents à rejoindre la plateforme !",
            "Partagez cette expérience avec votre famille !",
            "Vos parents peuvent vous accompagner dans cette aventure !"
    );

    /**
     * Génère un message d'accueil personnalisé avec animation.
     *
     * <p>Cette méthode crée un message d'accueil personnalisé basé sur la langue
     * préférée de l'utilisateur, avec une animation aléatoire et une invitation
     * pour les parents. Le message inclut une signature "powered by YONK's LABs".</p>
     *
     * @param user L'utilisateur pour lequel générer le message d'accueil
     * @return Un message d'accueil personnalisé avec animation
     */
    public WelcomeMessageDto generateWelcomeMessage(User user) {
        StudentProfile profile = studentService.getByUser(user);
        if (profile == null) {
            // Si le profil n'existe pas, le créer automatiquement
            profile = studentService.createMinimalProfile(user);
        }
        
        String firstName = user.getFirstName() != null ? user.getFirstName() : extractFirstName(user.getEmail());
        String preferredLocale = user.getPreferredLocale() != null ? user.getPreferredLocale() : "fr";

        String welcomeText = getWelcomeText(preferredLocale);
        String animation = getRandomAnimation();
        String parentInvitation = getRandomParentInvitation();

        return WelcomeMessageDto.builder()
                .welcomeText(welcomeText + " (powered by YONK's LABs)")
                .firstName(firstName)
                .animation(animation)
                .parentInvitation(parentInvitation)
                .language(preferredLocale)
                .build();
    }

    /**
     * Génère un message d'accueil pour un étudiant mineur.
     *
     * <p>Cette méthode génère un message d'accueil spécialement adapté aux étudiants
     * mineurs, avec des informations spécifiques sur l'accompagnement requis
     * et les recommandations pour contacter un agent VisApp.</p>
     *
     * @param user L'utilisateur mineur pour lequel générer le message
     * @return Un message d'accueil spécial pour mineur
     */
    public WelcomeMessageDto generateMinorWelcomeMessage(User user) {
        StudentProfile profile = studentService.getByUser(user);
        if (profile == null) {
            // Si le profil n'existe pas, le créer automatiquement
            profile = studentService.createMinimalProfile(user);
        }
        
        String firstName = user.getFirstName() != null ? user.getFirstName() : extractFirstName(user.getEmail());
        String preferredLocale = user.getPreferredLocale() != null ? user.getPreferredLocale() : "fr";

        String welcomeText = getWelcomeText(preferredLocale);
        String animation = getRandomAnimation();
        String specialMessage = getMinorSpecialMessage(preferredLocale);

        return WelcomeMessageDto.builder()
                .welcomeText(welcomeText + " (powered by YONK's LABs)")
                .firstName(firstName)
                .animation(animation)
                .parentInvitation(specialMessage)
                .language(preferredLocale)
                .isMinor(true)
                .build();
    }

    /**
     * Sélectionne un message d'accueil dans la langue appropriée.
     *
     * @param locale La langue préférée de l'utilisateur
     * @return Un message d'accueil aléatoire dans la langue spécifiée
     */
    private String getWelcomeText(String locale) {
        return switch (locale.toLowerCase()) {
            case "en" -> getRandomFromList(ENGLISH_WELCOMES);
            case "it" -> getRandomFromList(ITALIAN_WELCOMES);
            default -> getRandomFromList(FRENCH_WELCOMES);
        };
    }

    /**
     * Génère un message spécial pour les étudiants mineurs dans la langue appropriée.
     *
     * @param locale La langue préférée de l'utilisateur
     * @return Un message spécial pour mineur dans la langue spécifiée
     */
    private String getMinorSpecialMessage(String locale) {
        return switch (locale.toLowerCase()) {
            case "en" -> "As a minor, we recommend contacting a VisApp Agent for family accommodation";
            case "it" -> "Come minorenne, ti consigliamo di contattare un Agente VisApp per l'alloggio familiare";
            default -> "En tant que mineur, nous vous recommandons de contacter un Agent VisApp pour l'hébergement familial";
        };
    }

    /**
     * Sélectionne une animation aléatoire parmi celles disponibles.
     *
     * @return Le nom d'une animation CSS aléatoire
     */
    private String getRandomAnimation() {
        return getRandomFromList(ANIMATIONS);
    }

    /**
     * Sélectionne un message d'invitation pour les parents aléatoirement.
     *
     * @return Un message d'invitation aléatoire pour les parents
     */
    private String getRandomParentInvitation() {
        return getRandomFromList(PARENT_INVITATIONS);
    }

    /**
     * Sélectionne un élément aléatoire dans une liste.
     *
     * @param list La liste dans laquelle sélectionner un élément
     * @return Un élément aléatoire de la liste
     */
    private String getRandomFromList(List<String> list) {
        return list.get(random.nextInt(list.size()));
    }

    /**
     * Extrait le prénom de l'utilisateur depuis son adresse email.
     *
     * <p>Cette méthode analyse l'adresse email pour extraire le prénom.
     * Elle suppose que l'email suit le format "prenom.nom@domaine.com"
     * et capitalise automatiquement la première lettre du prénom.</p>
     *
     * @param email L'adresse email de l'utilisateur
     * @return Le prénom extrait et capitalisé, ou "Étudiant" par défaut
     */
    private String extractFirstName(String email) {
        // Extraction basique du prénom depuis l'email
        String[] parts = email.split("@")[0].split("\\.");
        if (parts.length > 0) {
            String firstPart = parts[0];
            return firstPart.substring(0, 1).toUpperCase() + firstPart.substring(1).toLowerCase();
        }
        return "Étudiant";
    }



}
