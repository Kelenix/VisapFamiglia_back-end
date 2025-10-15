package it.vistafamiglia.configuration;

import it.vistafamiglia.user.entity.User;
import org.springframework.stereotype.Service;

/**
 * Service de gestion des messages personnalisés pour l'application VisApp Famiglia.
 * 
 * Ce service fournit des messages contextuels et personnalisés selon le type d'utilisateur
 * et l'action effectuée, améliorant l'expérience utilisateur avec des messages adaptés.
 */
@Service
public class MessageService {

    /**
     * Génère un message de confirmation personnalisé pour la soumission d'un dossier.
     */
    public String getDossierSubmissionMessage(User user, String dossierNumber, boolean isComplete) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Étudiant";
        
        if (isComplete) {
            return String.format("🎉 Félicitations %s ! Votre dossier %s a été soumis avec succès. " +
                    "Notre équipe va maintenant l'examiner attentivement.", firstName, dossierNumber);
        } else {
            return String.format("📋 Merci %s ! Votre dossier %s a été soumis. " +
                    "Vous pouvez encore ajouter des documents si nécessaire.", firstName, dossierNumber);
        }
    }

    /**
     * Génère un message de confirmation personnalisé pour l'approbation d'un dossier.
     */
    public String getDossierApprovalMessage(String dossierNumber) {
        return String.format("✅ Excellent ! Le dossier %s a été approuvé avec succès. " +
                "L'étudiant va recevoir une notification de cette excellente nouvelle !", dossierNumber);
    }

    /**
     * Génère un message de confirmation personnalisé pour le rejet d'un dossier.
     */
    public String getDossierRejectionMessage(String dossierNumber, String reason) {
        return String.format("⚠️ Le dossier %s a été rejeté. " +
                "Motif : %s. L'étudiant sera informé des corrections nécessaires.", 
                dossierNumber, reason != null ? reason : "Non spécifié");
    }

    /**
     * Génère un message de confirmation personnalisé pour la mise en révision d'un dossier.
     */
    public String getDossierReviewMessage(String dossierNumber) {
        return String.format("🔍 Le dossier %s a été mis en révision pour un examen approfondi. " +
                "L'étudiant sera informé de cette étape importante.", dossierNumber);
    }

    /**
     * Génère un message de confirmation personnalisé pour le renouvellement d'un dossier.
     */
    public String getDossierRenewalMessage(User user, String dossierNumber) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Étudiant";
        return String.format("🔄 Parfait %s ! Votre dossier %s a été renouvelé avec succès. " +
                "Vous pouvez maintenant ajouter de nouveaux documents et le soumettre à nouveau.", firstName, dossierNumber);
    }

    /**
     * Génère un message de confirmation personnalisé pour la suppression d'un dossier.
     */
    public String getDossierDeletionMessage(User user, String dossierNumber) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Étudiant";
        return String.format("🗑️ %s, votre dossier %s a été supprimé avec succès. " +
                "Vous pouvez créer un nouveau dossier à tout moment.", firstName, dossierNumber);
    }

    /**
     * Génère un message de confirmation personnalisé pour l'assignation d'un dossier.
     */
    public String getDossierAssignmentMessage(String dossierNumber, String agentName) {
        return String.format("📋 Le dossier %s a été assigné à %s avec succès. " +
                "L'agent va maintenant traiter ce dossier.", dossierNumber, agentName);
    }

    /**
     * Génère un message de confirmation personnalisé pour le retrait d'un dossier de la liste d'un agent.
     */
    public String getDossierRemovalMessage(String dossierNumber) {
        return String.format("📁 Le dossier %s a été retiré de votre liste avec succès. " +
                "Le dossier reste visible pour l'étudiant.", dossierNumber);
    }

    /**
     * Génère un message de confirmation personnalisé pour la vérification d'un document.
     */
    public String getDocumentVerificationMessage(String documentType) {
        return String.format("✅ Le document %s a été vérifié avec succès. " +
                "Il est maintenant considéré comme valide.", documentType);
    }

    /**
     * Génère un message de confirmation personnalisé pour le rejet d'un document.
     */
    public String getDocumentRejectionMessage(String documentType, String reason) {
        return String.format("❌ Le document %s a été rejeté. " +
                "Motif : %s. L'étudiant devra fournir un nouveau document.", 
                documentType, reason != null ? reason : "Non conforme");
    }

    /**
     * Génère un message de confirmation personnalisé pour la suppression d'un document.
     */
    public String getDocumentDeletionMessage(User user, String documentType) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Utilisateur";
        return String.format("🗑️ %s, votre document %s a été supprimé avec succès. " +
                "Vous pouvez uploader un nouveau document si nécessaire.", firstName, documentType);
    }

    /**
     * Génère un message de confirmation personnalisé pour la mise à jour d'un document.
     */
    public String getDocumentUpdateMessage(User user, String documentType) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Utilisateur";
        return String.format("📝 %s, votre document %s a été mis à jour avec succès.", firstName, documentType);
    }

    /**
     * Génère un message de confirmation personnalisé pour la création d'un dossier.
     */
    public String getDossierCreationMessage(User user, String dossierNumber) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Étudiant";
        return String.format("🎯 Parfait %s ! Votre dossier %s a été créé avec succès. " +
                "Vous pouvez maintenant ajouter vos documents requis.", firstName, dossierNumber);
    }

    /**
     * Génère un message de confirmation personnalisé pour la mise à jour d'un dossier.
     */
    public String getDossierUpdateMessage(User user, String dossierNumber) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "Étudiant";
        return String.format("✏️ %s, votre dossier %s a été mis à jour avec succès.", firstName, dossierNumber);
    }
}
