package it.vistafamiglia.vistafamilgia.entity;

public enum NotificationType {
    INFO, //Informations générales, actu, rappels
    DOCUMENT, //Notification liée à un document (upload, validation, rejet)
    RENDEZ_VOUS, //Notification liée à une prise de rendez-vous ambassade ou autre
    ADMIN, //Notification administrative envoyée par un agent ou un admin
    DOCUMENT_APPROVED,     // Document approuvé
    DOCUMENT_REJECTED,     // Document rejeté
    VISA_STATUS_UPDATE,    // Mise à jour statut visa
    NEW_MESSAGE,           // Nouveau message
    FORUM_REPLY,           // Réponse forum
    PAYMENT_CONFIRMATION,  // Confirmation paiement
    SYSTEM_MAINTENANCE,    // Maintenance système
    MISE_A_JOUR_DU_COMPTE,        // Mise à jour compte
    RAPPEL_DE_LA_DATE_LIMITE,     // Rappel échéance
    BIENVENUE               // Message de bienvenue
}
