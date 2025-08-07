package it.vistafamiglia.vistafamilgia.entity;

public enum VisaStatus {
    INCOMPLET, //Le dossier n’est pas encore complet ou contient des éléments manquants
    EN_ATTENTE, //Le dossier a été soumis mais pas encore validé par un agent
    VALIDE, //Le dossier a été validé
    REJETE //Le dossier a été refusé ou jugé invalide
}
