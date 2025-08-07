package it.vistafamiglia.vistafamilgia.entity;

public enum SubscriptionStatus {
    ACTIF, //Le service premium est actif (bourse en cours, billet réservé, etc.)
    EXPIRE, //Le service est terminé ou a dépassé sa date de validité
    EN_ATTENTE, //En attente de validation, paiement ou d’une action de l’utilisateur
    EN_INSTANCE,     // En attente
    ACTIVE,      // Actif
    PERIME,     // Expiré
    ANNULE,   // Annulé
    REMBOURSE    // Remboursé
}
