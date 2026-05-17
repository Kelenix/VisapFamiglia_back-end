import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AgentService, AgentDashboard, DossierResponse, DocumentResponse } from '../../../services/agent.service';
import { AuthService } from '../../../services/auth.service';
import { MessageService } from '../../../services/message.service';
import { DialogService } from '../../../services/dialog.service';
import { DossierService } from '../../../services/dossier.service';
import { DocumentService } from '../../../services/document.service';
import { MessagingService } from '../../../services/messaging.service';
import { NotificationService } from '../../../services/notification.service';
import { AgentNavComponent } from '../../../components/agent-nav/agent-nav';

@Component({
  selector: 'app-agent-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, AgentNavComponent],
  templateUrl: './agent-dashboard.component.html',
  styleUrls: ['./agent-dashboard.component.css']
})
export class AgentDashboardComponent implements OnInit, OnDestroy {
  dashboard: AgentDashboard | null = null;
  pendingDossiers: DossierResponse[] = [];
  inReviewDossiers: DossierResponse[] = [];
  processedDossiers: DossierResponse[] = [];
  allDossiers: DossierResponse[] = [];
  pendingDocuments: DocumentResponse[] = [];
  inReviewDocuments: DocumentResponse[] = [];
  
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  
  // Onglets
  activeTab: 'dashboard' | 'dossiers' | 'documents' | 'all-dossiers' | 'in-review' = 'dashboard';
  
  // Modal de rejet de dossier
  showRejectModal = false;
  selectedDossierId: string | null = null;
  rejectReason = '';

  // Compteurs pour les badges
  unreadMessageCount = 0;
  unreadNotificationCount = 0;
  private updateInterval: any = null;
  private autoReloadInterval: any = null;
  private globalErrorHandler: ((event: ErrorEvent) => void) | null = null;
  
  // Motifs rapides prédéfinis pour le rejet de dossier
  quickReasons = [
    'Documents manquants ou incomplets',
    'Documents non conformes aux exigences',
    'Informations personnelles incorrectes',
    'Justificatifs financiers insuffisants',
    'Documents non traduits en italien',
    'Certificats de langue non valides',
    'Problème de cohérence dans le dossier'
  ];

  constructor(
    private agentService: AgentService,
    private authService: AuthService,
    private messageService: MessageService,
    private dialogService: DialogService,
    private dossierService: DossierService,
    private documentService: DocumentService,
    private router: Router,
    private messagingService: MessagingService,
    private notificationService: NotificationService
  ) {}

  ngOnInit() {
    this.loadDashboard();
    this.loadAllDossiers();
    this.loadUnreadCounts();
    
    // Recharger automatiquement les données toutes les 30 secondes
    this.autoReloadInterval = setInterval(() => {
      this.loadDashboard();
      this.loadAllDossiers();
      this.loadUnreadCounts();
    }, 30000);

    // Mettre à jour les compteurs toutes les 30 secondes
    this.updateInterval = setInterval(() => {
      this.loadUnreadCounts();
    }, 30000);

    // Gestion globale des erreurs (référence stockée pour nettoyage dans ngOnDestroy)
    this.globalErrorHandler = (event: ErrorEvent) => {
      if (event.error?.message?.includes('Ce dossier n\'est pas assigné à cet agent')) {
        this.error = 'Erreur d\'accès au dossier. Veuillez actualiser la page et réessayer.';
        setTimeout(() => this.error = null, 10000);
      }
    };
    window.addEventListener('error', this.globalErrorHandler);
  }

  ngOnDestroy() {
    if (this.autoReloadInterval) {
      clearInterval(this.autoReloadInterval);
    }
    if (this.updateInterval) {
      clearInterval(this.updateInterval);
    }
    if (this.globalErrorHandler) {
      window.removeEventListener('error', this.globalErrorHandler);
    }
  }

  /**
   * Charge les compteurs de messages et notifications non lus
   */
  loadUnreadCounts(): void {
    // Charger le compteur de messages non lus
    this.messagingService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadMessageCount = response?.unreadCount || 0;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du compteur de messages:', error);
        this.unreadMessageCount = 0;
      }
    });

    // Charger le compteur de notifications non lues
    this.notificationService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadNotificationCount = response?.unreadCount || 0;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du compteur de notifications:', error);
        this.unreadNotificationCount = 0;
      }
    });
  }

  loadDashboard() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    console.log('=== DEBUG: Chargement du dashboard...');
    this.agentService.getDashboard().subscribe({
      next: (dashboard) => {
        console.log('=== DEBUG: Dashboard reçu du backend:', dashboard);
        console.log('=== DEBUG: statistics =', dashboard.statistics);
        console.log('=== DEBUG: rejectedDossiers =', dashboard.statistics?.rejectedDossiers);
        console.log('=== DEBUG: approvedDossiers =', dashboard.statistics?.approvedDossiers);
        console.log('=== DEBUG: totalDossiers =', dashboard.statistics?.totalDossiers);
        this.dashboard = dashboard;
        this.isLoading = false;
      },
      error: (error) => {
        this.error = '❌ Erreur lors du chargement du dashboard: ' + (error.error?.message || error.message);
        this.isLoading = false;
        setTimeout(() => this.error = null, 10000);
        console.error('Erreur dashboard:', error);
      }
    });

    // Charger aussi les dossiers assignés
    this.loadPendingDossiers();
    this.loadInReviewDossiers();
  }

  loadPendingDossiers() {
    this.isLoading = true;
    this.error = null;

    this.agentService.getPendingDossiers().subscribe({
      next: (dossiers) => {
        this.pendingDossiers = dossiers;
        this.isLoading = false;
      },
      error: (error) => {
        this.error = 'Erreur lors du chargement des dossiers en attente';
        this.isLoading = false;
        console.error('Erreur dossiers en attente:', error);
      }
    });
  }

  loadInReviewDossiers() {
    this.isLoading = true;
    this.error = null;

    this.agentService.getInReviewDossiers().subscribe({
      next: (dossiers) => {
        this.inReviewDossiers = dossiers;
        this.isLoading = false;
      },
      error: (error) => {
        this.error = 'Erreur lors du chargement des dossiers en révision';
        this.isLoading = false;
        console.error('Erreur dossiers en révision:', error);
      }
    });
  }

  loadPendingDocuments() {
    this.isLoading = true;
    this.error = null;

    this.agentService.getDocumentsPendingVerification().subscribe({
      next: (documents) => {
        this.pendingDocuments = documents;
        this.isLoading = false;
      },
      error: (error) => {
        this.error = 'Erreur lors du chargement des documents en attente';
        this.isLoading = false;
        console.error('Erreur documents en attente:', error);
      }
    });
  }

  loadInReviewDocuments() {
    this.isLoading = true;
    this.error = null;

    this.agentService.getDocumentsInReview().subscribe({
      next: (documents) => {
        this.inReviewDocuments = documents;
        this.isLoading = false;
      },
      error: (error) => {
        this.error = 'Erreur lors du chargement des documents en révision';
        this.isLoading = false;
        console.error('Erreur documents en révision:', error);
      }
    });
  }


  setActiveTab(tab: 'dashboard' | 'dossiers' | 'documents' | 'all-dossiers' | 'in-review') {
    this.activeTab = tab;
    
    switch (tab) {
      case 'dossiers':
        this.loadPendingDossiers();
        this.loadInReviewDossiers();
        break;
      case 'in-review':
        this.loadInReviewDossiers();
        break;
      case 'documents':
        this.loadPendingDocuments();
        this.loadInReviewDocuments();
        break;
      case 'all-dossiers':
        this.loadAllDossiers();
        break;
    }
  }


  getStatusLabel(status: string, rejectionReason?: string): string {
    console.log('=== DEBUG: getStatusLabel called with status:', status, 'rejectionReason:', rejectionReason);
    
    // Correction de cohérence : si il y a un motif de rejet, le statut doit être REJECTED
    if (rejectionReason && rejectionReason.trim() !== '') {
      console.log('=== DEBUG: Correction de cohérence - dossier avec motif de rejet forcé en REJECTED');
      return 'Rejeté';
    }
    
    switch (status) {
      case 'DRAFT':
        return 'Brouillon';
      case 'SUBMITTED':
        return 'Soumis';
      case 'IN_REVIEW':
        return 'En révision';
      case 'APPROVED':
        return 'Approuvé';
      case 'REJECTED':
        return 'Rejeté';
      default:
        console.log('=== DEBUG: Unknown status:', status);
        return status;
    }
  }

  getVerificationStatusBadgeClass(status: string): string {
    switch (status) {
      case 'UPLOADED':
        return 'badge-warning';
      case 'IN_REVIEW':
        return 'badge-info';
      case 'VERIFIED':
        return 'badge-success';
      case 'REJECTED':
        return 'badge-danger';
      default:
        return 'badge-secondary';
    }
  }

  getVerificationStatusLabel(status: string): string {
    switch (status) {
      case 'UPLOADED':
        return 'En attente';
      case 'IN_REVIEW':
        return 'En révision';
      case 'VERIFIED':
        return 'Vérifié';
      case 'REJECTED':
        return 'Rejeté';
      default:
        return status;
    }
  }

  /**
   * Met un dossier en révision
   */
  reviewDossier(dossierId: string) {
    // Trouver le dossier dans la liste pour obtenir le numéro
    const dossier = this.allDossiers.find(d => d.id === dossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.dialogService.showDossierReviewConfirm(dossier.dossierNumber).then((result: any) => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;
        this.success = null;

        this.agentService.reviewDossier(dossierId).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = this.messageService.getDossierReviewMessage(dossier.dossierNumber);
            this.loadDashboard();
            this.loadAllDossiers(); // Recharger aussi la liste des dossiers
            setTimeout(() => this.success = null, 8000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = '❌ Erreur lors de la mise en révision: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 10000);
          }
        });
      }
    });
  }

  /**
   * Approuve un dossier
   */
  approveDossier(dossierId: string) {
    // Trouver le dossier dans la liste pour obtenir le numéro
    const dossier = this.allDossiers.find(d => d.id === dossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.dialogService.showDossierApprovalConfirm(dossier.dossierNumber).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;
        this.success = null;

        this.agentService.approveDossier(dossierId).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = this.messageService.getDossierApprovalMessage(dossier.dossierNumber);
            this.loadDashboard();
            this.loadAllDossiers(); // Recharger aussi la liste des dossiers
            setTimeout(() => this.success = null, 8000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = '❌ Erreur lors de l\'approbation: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 10000);
          }
        });
      }
    });
  }

  /**
   * Ouvre le modal de rejet de dossier
   */
  rejectDossier(dossierId: string) {
    this.selectedDossierId = dossierId;
    this.rejectReason = '';
    this.showRejectModal = true;
  }

  /**
   * Ferme le modal de rejet
   */
  closeRejectModal() {
    this.showRejectModal = false;
    this.selectedDossierId = null;
    this.rejectReason = '';
  }

  /**
   * Sélectionne un motif rapide
   */
  selectQuickReason(reason: string) {
    this.rejectReason = reason;
  }

  /**
   * Gère la saisie du motif
   */
  onReasonInput() {
    // Validation en temps réel si nécessaire
  }

  /**
   * Vérifie si le rejet peut être confirmé
   */
  canConfirmReject(): boolean {
    return this.rejectReason.trim().length >= 10;
  }

  /**
   * Confirme le rejet du dossier
   */
  confirmReject() {
    if (!this.selectedDossierId || !this.canConfirmReject()) return;

    // Trouver le dossier dans la liste pour obtenir le numéro
    const dossier = this.allDossiers.find(d => d.id === this.selectedDossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.isLoading = true;
    this.error = null;
    this.success = null;

    this.agentService.rejectDossier(this.selectedDossierId, this.rejectReason.trim()).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = this.messageService.getDossierRejectionMessage(dossier.dossierNumber, this.rejectReason.trim());
        this.closeRejectModal();
        this.loadDashboard();
        this.loadAllDossiers(); // Recharger aussi la liste des dossiers
        setTimeout(() => this.success = null, 10000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = '❌ Erreur lors du rejet: ' + (error.error?.message || error.message);
        setTimeout(() => this.error = null, 10000);
      }
    });
  }

  /**
   * Affiche les détails d'un dossier
   */
  viewDossierDetails(dossier: any) {
    console.log('=== DEBUG: Tentative d\'accès aux détails du dossier:', dossier.id);
    console.log('=== DEBUG: Statut du dossier:', dossier.dossierStatus);
    console.log('=== DEBUG: Agent assigné:', dossier.assignedAgent);
    
    // Vérifier si le dossier est accessible
    if (dossier.dossierStatus === 'SUBMITTED' && dossier.assignedAgent === null) {
      // Dossier disponible pour assignation
      console.log('=== DEBUG: Dossier disponible pour assignation');
    } else if (dossier.dossierStatus === 'IN_REVIEW' && dossier.assignedAgent) {
      // Dossier assigné à un agent
      console.log('=== DEBUG: Dossier assigné à un agent');
    }
    
    this.router.navigate(['/agent/dossier', dossier.id]);
  }

  /**
   * Retour à la page précédente
   */
  goBack() {
    this.router.navigate(['/']);
  }

  /**
   * Charge tous les dossiers (tous statuts)
   */
  loadAllDossiers() {
    this.isLoading = true;
    this.error = null;

    this.agentService.getAllDossiers().subscribe({
      next: (dossiers) => {
        console.log('=== DEBUG: Dossiers reçus du backend:', dossiers);
        dossiers.forEach((dossier, index) => {
          console.log(`=== DEBUG: Dossier ${index}:`, {
            id: dossier.id,
            status: dossier.dossierStatus,
            rejectionReason: dossier.rejectionReason,
            dossierNumber: dossier.dossierNumber
          });
        });
        this.allDossiers = dossiers;
        this.processedDossiers = dossiers.filter(d => 
          d.dossierStatus === 'APPROVED' || d.dossierStatus === 'REJECTED'
        );
        this.isLoading = false;
        console.log('Tous les dossiers chargés:', dossiers);
      },
      error: (error) => {
        this.error = 'Erreur lors du chargement de tous les dossiers';
        this.isLoading = false;
        console.error('Erreur tous les dossiers:', error);
      }
    });
  }

  /**
   * Retire un dossier de la liste de l'agent (ne supprime pas le dossier source de l'étudiant)
   */
  removeDossierFromList(dossierId: string) {
    // Trouver le dossier dans la liste pour obtenir le numéro
    const dossier = this.allDossiers.find(d => d.id === dossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.dialogService.showDossierRemovalConfirm(dossier.dossierNumber).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;
        this.success = null;

        this.agentService.deleteDossier(dossierId).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = this.messageService.getDossierRemovalMessage(dossier.dossierNumber);
            this.loadAllDossiers(); // Recharger la liste
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = '❌ Erreur lors du retrait: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 10000);
          }
        });
      }
    });
  }

  /**
   * Vérifie si un dossier est assigné à l'agent connecté
   */
  isDossierAssignedToMe(dossier: DossierResponse): boolean {
    if (!dossier.assignedAgent) {
      return false;
    }
    const currentUser = this.authService.getCurrentUserValue();
    return currentUser !== null && dossier.assignedAgent.id === currentUser.id;
  }

  /**
   * Vérifie si un dossier peut être assigné par l'agent (non assigné et en statut SUBMITTED)
   */
  canAssignDossier(dossier: DossierResponse): boolean {
    return dossier.dossierStatus === 'SUBMITTED' && !dossier.assignedAgent;
  }

  /**
   * Vérifie si un dossier peut être traité par l'agent (assigné à lui et en statut SUBMITTED ou IN_REVIEW)
   */
  canProcessDossier(dossier: DossierResponse): boolean {
    return this.isDossierAssignedToMe(dossier) && 
           (dossier.dossierStatus === 'SUBMITTED' || dossier.dossierStatus === 'IN_REVIEW');
  }

  /**
   * Retourne la classe CSS pour la carte de dossier selon le statut
   */
  getDossierCardClass(status: string): string {
    switch (status) {
      case 'APPROVED':
        return 'approved';
      case 'REJECTED':
        return 'rejected';
      case 'SUBMITTED':
        return 'submitted';
      case 'IN_REVIEW':
        return 'review';
      default:
        return 'draft';
    }
  }

  /**
   * Retourne la classe CSS pour le badge de statut
   */
  getStatusBadgeClass(status: string, rejectionReason?: string): string {
    console.log('=== DEBUG: getStatusBadgeClass called with status:', status, 'rejectionReason:', rejectionReason);
    
    // Correction de cohérence : si il y a un motif de rejet, le badge doit être rouge
    if (rejectionReason && rejectionReason.trim() !== '') {
      console.log('=== DEBUG: Correction de cohérence - badge forcé en rouge pour dossier rejeté');
      return 'badge-danger';
    }
    
    switch (status) {
      case 'APPROVED':
        return 'badge-success';
      case 'REJECTED':
        return 'badge-danger';
      case 'SUBMITTED':
        return 'badge-warning';
      case 'IN_REVIEW':
        return 'badge-info';
      default:
        console.log('=== DEBUG: Unknown status for badge:', status);
        return 'badge-secondary';
    }
  }

  /**
   * Déconnexion
   */
  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
