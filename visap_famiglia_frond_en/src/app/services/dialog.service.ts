import { Injectable, ComponentRef, ViewContainerRef, TemplateRef } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

export interface DialogConfig {
  title: string;
  message: string;
  confirmText: string;
  cancelText: string;
  type: 'warning' | 'info' | 'success' | 'danger';
  showIcon?: boolean;
  icon?: string;
}

export interface DialogResult {
  confirmed: boolean;
  data?: any;
}

@Injectable({
  providedIn: 'root'
})
export class DialogService {
  private dialogSubject = new BehaviorSubject<{
    visible: boolean;
    config: DialogConfig;
    loading: boolean;
  }>({
    visible: false,
    config: {
      title: 'Confirmation',
      message: 'Êtes-vous sûr de vouloir continuer ?',
      confirmText: 'Confirmer',
      cancelText: 'Annuler',
      type: 'warning',
      showIcon: true
    },
    loading: false
  });

  private resolveCallback?: (result: DialogResult) => void;

  constructor() {}

  /**
   * Affiche un dialogue de confirmation personnalisé
   */
  showConfirm(config: Partial<DialogConfig>): Promise<DialogResult> {
    return new Promise((resolve) => {
      this.resolveCallback = resolve;
      
      const fullConfig: DialogConfig = {
        title: config.title || 'Confirmation',
        message: config.message || 'Êtes-vous sûr de vouloir continuer ?',
        confirmText: config.confirmText || 'Confirmer',
        cancelText: config.cancelText || 'Annuler',
        type: config.type || 'warning',
        showIcon: config.showIcon !== false,
        icon: config.icon
      };

      this.dialogSubject.next({
        visible: true,
        config: fullConfig,
        loading: false
      });
    });
  }

  /**
   * Affiche un dialogue de confirmation pour la soumission d'un dossier
   */
  showDossierSubmissionConfirm(dossierNumber: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Soumettre le dossier',
      message: `Êtes-vous sûr de vouloir soumettre le dossier ${dossierNumber} ?\n\nCette action est irréversible et votre dossier sera transmis à notre équipe pour traitement.`,
      confirmText: 'Soumettre',
      cancelText: 'Annuler',
      type: 'warning',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour la suppression d'un dossier
   */
  showDossierDeletionConfirm(dossierNumber: string, status: string): Promise<DialogResult> {
    let message = `Êtes-vous sûr de vouloir supprimer le dossier ${dossierNumber} ?`;
    let type: 'warning' | 'danger' = 'warning';

    switch (status) {
      case 'SUBMITTED':
        message = `⚠️ Attention ! Le dossier ${dossierNumber} a été soumis.\n\nÊtes-vous sûr de vouloir le supprimer ? Cette action est irréversible.`;
        type = 'danger';
        break;
      case 'APPROVED':
        message = `🚨 Attention ! Le dossier ${dossierNumber} a été approuvé.\n\nÊtes-vous sûr de vouloir le supprimer ? Cette action est irréversible.`;
        type = 'danger';
        break;
      case 'REJECTED':
        message = `Le dossier ${dossierNumber} a été rejeté.\n\nÊtes-vous sûr de vouloir le supprimer ?`;
        type = 'warning';
        break;
      default:
        message = `Êtes-vous sûr de vouloir supprimer le dossier ${dossierNumber} ?\n\nCette action est irréversible.`;
        type = 'warning';
    }

    return this.showConfirm({
      title: 'Supprimer le dossier',
      message: message,
      confirmText: 'Supprimer',
      cancelText: 'Annuler',
      type: type,
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour l'approbation d'un dossier
   */
  showDossierApprovalConfirm(dossierNumber: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Approuver le dossier',
      message: `Êtes-vous sûr de vouloir approuver le dossier ${dossierNumber} ?\n\nCette action va notifier l'étudiant de l'approbation de son dossier.`,
      confirmText: 'Approuver',
      cancelText: 'Annuler',
      type: 'success',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour le rejet d'un dossier
   */
  showDossierRejectionConfirm(dossierNumber: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Rejeter le dossier',
      message: `Êtes-vous sûr de vouloir rejeter le dossier ${dossierNumber} ?\n\nCette action va notifier l'étudiant du rejet de son dossier.`,
      confirmText: 'Rejeter',
      cancelText: 'Annuler',
      type: 'danger',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour le retrait d'un dossier de la liste d'un agent
   */
  showDossierRemovalConfirm(dossierNumber: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Retirer le dossier',
      message: `Êtes-vous sûr de vouloir retirer le dossier ${dossierNumber} de votre liste ?\n\nLe dossier restera visible pour l'étudiant.`,
      confirmText: 'Retirer',
      cancelText: 'Annuler',
      type: 'info',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour le renouvellement d'un dossier
   */
  showDossierRenewalConfirm(dossierNumber: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Renouveler le dossier',
      message: `Êtes-vous sûr de vouloir renouveler le dossier ${dossierNumber} ?\n\nVous pourrez ajouter des documents et le soumettre à nouveau.`,
      confirmText: 'Renouveler',
      cancelText: 'Annuler',
      type: 'info',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour la mise en révision d'un dossier
   */
  showDossierReviewConfirm(dossierNumber: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Mettre en révision',
      message: `Êtes-vous sûr de vouloir mettre le dossier ${dossierNumber} en révision ?\n\nLe dossier sera examiné en détail par l'administration.`,
      confirmText: 'Mettre en révision',
      cancelText: 'Annuler',
      type: 'info',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour la suppression d'un document
   */
  showDocumentDeletionConfirm(documentType: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Supprimer le document',
      message: `Êtes-vous sûr de vouloir supprimer ce document ${documentType} ?\n\nCette action est irréversible.`,
      confirmText: 'Supprimer',
      cancelText: 'Annuler',
      type: 'warning',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour la vérification d'un document
   */
  showDocumentVerificationConfirm(documentType: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Vérifier le document',
      message: `Êtes-vous sûr de vouloir marquer ce document ${documentType} comme vérifié ?\n\nCette action confirme que le document est conforme.`,
      confirmText: 'Vérifier',
      cancelText: 'Annuler',
      type: 'success',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour le rejet d'un document
   */
  showDocumentRejectionConfirm(documentType: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Rejeter le document',
      message: `Êtes-vous sûr de vouloir rejeter ce document ${documentType} ?\n\nL'étudiant devra fournir un nouveau document.`,
      confirmText: 'Rejeter',
      cancelText: 'Annuler',
      type: 'danger',
      showIcon: true
    });
  }


  /**
   * Affiche un dialogue de confirmation pour l'annulation de soumission
   */
  showCancelSubmissionConfirm(): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Annuler la soumission',
      message: 'Êtes-vous sûr de vouloir annuler la soumission du diplôme B2 ?\n\nVous pourrez recommencer plus tard.',
      confirmText: 'Annuler',
      cancelText: 'Continuer',
      type: 'warning',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de succès pour le paiement
   */
  showPaymentSuccessDialog(): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Paiement réussi',
      message: '🎉 Paiement simulé avec succès !\n\nEn réalité, vous seriez redirigé vers le système de paiement.',
      confirmText: 'Continuer',
      cancelText: '',
      type: 'success',
      showIcon: true
    });
  }

  /**
   * Confirme l'action du dialogue
   */
  confirm(): void {
    if (this.resolveCallback) {
      this.resolveCallback({ confirmed: true });
      this.resolveCallback = undefined;
    }
    this.hide();
  }

  /**
   * Annule l'action du dialogue
   */
  cancel(): void {
    if (this.resolveCallback) {
      this.resolveCallback({ confirmed: false });
      this.resolveCallback = undefined;
    }
    this.hide();
  }

  /**
   * Ferme le dialogue
   */
  hide(): void {
    this.dialogSubject.next({
      visible: false,
      config: this.dialogSubject.value.config,
      loading: false
    });
  }

  /**
   * Met à jour l'état de chargement
   */
  setLoading(loading: boolean): void {
    this.dialogSubject.next({
      visible: this.dialogSubject.value.visible,
      config: this.dialogSubject.value.config,
      loading: loading
    });
  }

  /**
   * Obtient l'état actuel du dialogue
   */
  getDialogState(): Observable<{ visible: boolean; config: DialogConfig; loading: boolean }> {
    return this.dialogSubject.asObservable();
  }

  /**
   * Affiche un dialogue de confirmation pour la suppression d'un agent
   */
  showParentDeletionConfirm(email: string, firstName: string, lastName: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Supprimer le parent',
      message: `Êtes-vous sûr de vouloir supprimer le parent ${firstName} ${lastName} (${email}) ?\n\nCette action supprimera également tous les liens parent-enfant associés. Cette action est irréversible.`,
      confirmText: 'Supprimer',
      cancelText: 'Annuler',
      type: 'danger',
      showIcon: true
    });
  }

  showAgentDeletionConfirm(email: string, firstName: string, lastName: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Supprimer l\'agent',
      message: `Êtes-vous sûr de vouloir supprimer l'agent ${firstName} ${lastName} (${email}) ?\n\nCette action est irréversible et supprimera toutes les données associées à cet agent.`,
      confirmText: 'Supprimer',
      cancelText: 'Annuler',
      type: 'danger',
      showIcon: true
    });
  }

  /**
   * Affiche un dialogue de confirmation pour la fin d'une assignation premium
   */
  showAssignmentEndConfirm(studentFirstName: string, studentLastName: string, agentFirstName: string, agentLastName: string): Promise<DialogResult> {
    return this.showConfirm({
      title: 'Terminer l\'assignation premium',
      message: `Êtes-vous sûr de vouloir terminer l'assignation premium de ${studentFirstName} ${studentLastName} avec l'agent ${agentFirstName} ${agentLastName} ?\n\nCette action notifiera l'étudiant et l'agent de la fin de l'assignation.`,
      confirmText: 'Terminer',
      cancelText: 'Annuler',
      type: 'warning',
      showIcon: true
    });
  }
}
