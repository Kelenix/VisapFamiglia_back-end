package it.vistafamiglia.vistafamilgia.entity;

public enum ServiceStatus {
    ACTIF, //Le service premium est actif (bourse en cours, billet réservé, etc.)
    EXPIRÉ, //Le service est terminé ou a dépassé sa date de validité
    EN_ATTENTE //En attente de validation, paiement ou d’une action de l’utilisateur
}
