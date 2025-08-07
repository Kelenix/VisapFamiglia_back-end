package it.vistafamiglia.vistafamilgia.entity;


public enum VisaApplicationStatus {
    INCOMPLET, //Le dossier n’est pas encore complet ou contient des éléments manquants
    EN_ATTENTE, //Le dossier a été soumis mais pas encore validé par un agent
    VALIDE, //Le dossier a été validé
    REJETE, //Le dossier a été refusé ou jugé invalide
    TERMINE,// Terminé
    BROUILLON,// Brouillon
    DOCUMENTS_REQUIS, // Documents requi
    EN_COURS_DEXAMEN,// En cours d'examen
}
