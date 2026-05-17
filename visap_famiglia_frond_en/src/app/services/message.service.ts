import { Injectable } from '@angular/core';
import { AuthService, UserDto } from './auth.service';

/**
 * Service de gestion des messages personnalisés pour l'application VisApp Famiglia.
 * 
 * Ce service fournit des messages contextuels et personnalisés selon le type d'utilisateur
 * et l'action effectuée, améliorant l'expérience utilisateur avec des messages adaptés.
 */
@Injectable({
  providedIn: 'root'
})
export class MessageService {

  constructor(private authService: AuthService) {}

  /**
   * Génère un message de confirmation personnalisé pour la soumission d'un dossier.
   */
  getDossierSubmissionMessage(dossierNumber: string, isComplete: boolean): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Étudiant';
    
    if (isComplete) {
      return `🎉 Félicitations ${firstName} ! Votre dossier ${dossierNumber} a été soumis avec succès. Notre équipe va maintenant l'examiner attentivement.`;
    } else {
      return `📋 Merci ${firstName} ! Votre dossier ${dossierNumber} a été soumis. Vous pouvez encore ajouter des documents si nécessaire.`;
    }
  }

  /**
   * Génère un message de confirmation personnalisé pour l'approbation d'un dossier.
   */
  getDossierApprovalMessage(dossierNumber: string): string {
    return `✅ Excellent ! Le dossier ${dossierNumber} a été approuvé avec succès. L'étudiant va recevoir une notification de cette excellente nouvelle !`;
  }

  /**
   * Génère un message de confirmation personnalisé pour le rejet d'un dossier.
   */
  getDossierRejectionMessage(dossierNumber: string, reason?: string): string {
    return `⚠️ Le dossier ${dossierNumber} a été rejeté. Motif : ${reason || 'Non spécifié'}. L'étudiant sera informé des corrections nécessaires.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la mise en révision d'un dossier.
   */
  getDossierReviewMessage(dossierNumber: string): string {
    return `🔍 Le dossier ${dossierNumber} a été mis en révision pour un examen approfondi. L'étudiant sera informé de cette étape importante.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour le renouvellement d'un dossier.
   */
  getDossierRenewalMessage(dossierNumber: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Étudiant';
    return `🔄 Parfait ${firstName} ! Votre dossier ${dossierNumber} a été renouvelé avec succès. Vous pouvez maintenant ajouter de nouveaux documents et le soumettre à nouveau.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la suppression d'un dossier.
   */
  getDossierDeletionMessage(dossierNumber: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Étudiant';
    return `${firstName}, votre dossier ${dossierNumber} a été supprimé avec succès. Vous pouvez créer un nouveau dossier à tout moment.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour l'assignation d'un dossier.
   */
  getDossierAssignmentMessage(dossierNumber: string, agentName: string): string {
    return `📋 Le dossier ${dossierNumber} a été assigné à ${agentName} avec succès. L'agent va maintenant traiter ce dossier.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour le retrait d'un dossier de la liste d'un agent.
   */
  getDossierRemovalMessage(dossierNumber: string): string {
    return `📁 Le dossier ${dossierNumber} a été retiré de votre liste avec succès. Le dossier reste visible pour l'étudiant.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la vérification d'un document.
   */
  getDocumentVerificationMessage(documentType: string): string {
    return `✅ Le document ${documentType} a été vérifié avec succès. Il est maintenant considéré comme valide.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour le rejet d'un document.
   */
  getDocumentRejectionMessage(documentType: string, reason?: string): string {
    return `❌ Le document ${documentType} a été rejeté. Motif : ${reason || 'Non conforme'}. L'étudiant devra fournir un nouveau document.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la suppression d'un document.
   */
  getDocumentDeletionMessage(documentType: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Utilisateur';
    return `${firstName}, votre document ${documentType} a été supprimé avec succès. Vous pouvez uploader un nouveau document si nécessaire.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la mise à jour d'un document.
   */
  getDocumentUpdateMessage(documentType: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Utilisateur';
    return `${firstName}, votre document ${documentType} a été mis à jour avec succès.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la création d'un dossier.
   */
  getDossierCreationMessage(dossierNumber: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Étudiant';
    return `🎯 Parfait ${firstName} ! Votre dossier ${dossierNumber} a été créé avec succès. Vous pouvez maintenant ajouter vos documents requis.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la mise à jour d'un dossier.
   */
  getDossierUpdateMessage(dossierNumber: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Étudiant';
    return `${firstName}, votre dossier ${dossierNumber} a été mis à jour avec succès.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la soumission d'un document.
   */
  getDocumentSubmissionMessage(documentType: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Utilisateur';
    return `📄 ${firstName}, votre document ${documentType} a été uploadé avec succès. Il sera vérifié par notre équipe.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour l'assignation d'un garant.
   */
  getGuarantorAssignmentMessage(dossierNumber: string, guarantorName: string): string {
    return `🤝 Le garant ${guarantorName} a été assigné au dossier ${dossierNumber} avec succès. Il recevra une notification pour accepter ou refuser l'engagement.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour l'acceptation d'un engagement de garant.
   */
  getGuarantorAcceptanceMessage(dossierNumber: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Garant';
    return `✅ ${firstName}, vous avez accepté l'engagement pour le dossier ${dossierNumber}. Merci pour votre soutien !`;
  }

  /**
   * Génère un message de confirmation personnalisé pour le refus d'un engagement de garant.
   */
  getGuarantorRejectionMessage(dossierNumber: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Garant';
    return `❌ ${firstName}, vous avez refusé l'engagement pour le dossier ${dossierNumber}. L'étudiant sera informé et pourra chercher un autre garant.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la création d'un lien parent-enfant.
   */
  getParentLinkCreationMessage(childName: string): string {
    const user = this.authService.getCurrentUserValue();
    const firstName = user?.firstName || 'Parent';
    return `👨‍👩‍👧‍👦 ${firstName}, votre demande de liaison avec ${childName} a été créée avec succès. Elle sera vérifiée par notre équipe.`;
  }

  /**
   * Génère un message de confirmation personnalisé pour la vérification d'un lien parent-enfant.
   */
  getParentLinkVerificationMessage(parentName: string, childName: string, approved: boolean): string {
    if (approved) {
      return `✅ Le lien entre ${parentName} et ${childName} a été vérifié et approuvé. La relation parent-enfant est maintenant active.`;
    } else {
      return `❌ Le lien entre ${parentName} et ${childName} a été rejeté. Veuillez vérifier les informations fournies.`;
    }
  }

  /**
   * Génère un message de confirmation pour la création d'un agent
   */
  getAgentCreationMessage(email: string): string {
    return `✅ Agent créé avec succès ! Un email de confirmation a été envoyé à ${email}.`;
  }

  /**
   * Génère un message de confirmation pour la suppression d'un agent
   */
  getAgentDeletionMessage(email: string): string {
    return `✅ Agent ${email} supprimé avec succès. Toutes les données associées ont été supprimées.`;
  }

  /**
   * Génère un message de confirmation pour la modification d'un agent
   */
  getAgentUpdateMessage(email: string): string {
    return `✅ Agent ${email} modifié avec succès. Les modifications ont été sauvegardées.`;
  }

  // Messages pour les assignations premium
  getAssignmentSuccessMessage(studentFirstName: string, studentLastName: string, agentFirstName: string, agentLastName: string): string {
    return `✅ Étudiant premium ${studentFirstName} ${studentLastName} assigné avec succès à l'agent ${agentFirstName} ${agentLastName}`;
  }

  getAssignmentEndMessage(studentFirstName: string, studentLastName: string): string {
    return `✅ Assignation premium de ${studentFirstName} ${studentLastName} terminée avec succès`;
  }

  getNotificationMessage(type: string): string {
    const messages: { [key: string]: string } = {
      'PREMIUM_ASSIGNMENT': 'Vous avez été assigné à un agent premium',
      'AGENT_CONTACT': 'Votre agent premium vous a contacté',
      'DOSSIER_UPDATE': 'Votre dossier a été mis à jour',
      'SYSTEM_ANNOUNCEMENT': 'Annonce importante du système',
      'REMINDER': 'Rappel important'
    };
    return messages[type] || 'Nouvelle notification';
  }
}
