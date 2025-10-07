package it.vistafamiglia.dossier.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO pour la demande de contact avec un agent Visa.
 *
 * <p>Cette classe représente les informations nécessaires pour contacter
 * un agent Visa concernant un dossier spécifique. Elle inclut les
 * validations appropriées pour s'assurer que toutes les informations
 * requises sont fournies.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Data
public class ContactAgentRequest {

    /**
     * Sujet de la demande de contact.
     * 
     * <p>Décrit brièvement le motif de la demande de contact avec l'agent.
     * Doit être non vide et contenir entre 5 et 200 caractères.</p>
     */
    @NotBlank(message = "Le sujet est obligatoire")
    @Size(min = 5, max = 200, message = "Le sujet doit contenir entre 5 et 200 caractères")
    private String subject;

    /**
     * Message détaillé de la demande.
     * 
     * <p>Contient les détails de la demande de contact avec l'agent.
     * Doit être non vide et contenir entre 10 et 2000 caractères.</p>
     */
    @NotBlank(message = "Le message est obligatoire")
    @Size(min = 10, max = 2000, message = "Le message doit contenir entre 10 et 2000 caractères")
    private String message;

    /**
     * Type de contact préféré.
     * 
     * <p>Indique le mode de communication préféré pour la réponse :
     * - EMAIL : Réponse par email
     * - PHONE : Appel téléphonique
     * - CHAT : Chat en ligne
     * - TICKET : Création d'un ticket de support</p>
     */
    @NotNull(message = "Le type de contact est obligatoire")
    private ContactType preferredContactType;

    /**
     * Types de contact disponibles.
     */
    public enum ContactType {
        EMAIL("Réponse par email"),
        PHONE("Appel téléphonique"),
        CHAT("Chat en ligne"),
        TICKET("Ticket de support");

        private final String description;

        ContactType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
