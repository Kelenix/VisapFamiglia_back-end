package it.vistafamiglia.vistafamilgia.entity;

public enum NotificationType {
    INFO, //Informations générales, actu, rappels
    DOCUMENT, //Notification liée à un document (upload, validation, rejet)
    RENDEZVOUS, //Notification liée à une prise de rendez-vous ambassade ou autre
    ADMIN //Notification administrative envoyée par un agent ou un admin
}
