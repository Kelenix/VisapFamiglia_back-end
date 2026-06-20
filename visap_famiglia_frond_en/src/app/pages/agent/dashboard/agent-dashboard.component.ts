import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AgentService, AgentDashboard, DossierResponse, DocumentResponse } from '../../../services/agent.service';
import { AuthService } from '../../../services/auth.service';
import { environment } from '../../../../environments/environment';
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

  // Loading state — counter pattern to avoid race conditions
  private _loadingCount = 0;
  get isLoading(): boolean { return this._loadingCount > 0; }

  error: string | null = null;
  success: string | null = null;

  // Onglets
  activeTab: 'dashboard' | 'dossiers' | 'documents' | 'all-dossiers' | 'in-review' | 'reports' = 'dashboard';

  // Modal de rejet de dossier
  showRejectModal = false;
  selectedDossierId: string | null = null;
  rejectReason = '';

  // Compteurs pour les badges
  unreadMessageCount = 0;
  unreadNotificationCount = 0;
  private autoReloadInterval: any = null;
  private globalErrorHandler: ((event: ErrorEvent) => void) | null = null;

  // Demandes de contact
  contactRequests: any[] = [];
  resolvingId: string | null = null;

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
    private http: HttpClient,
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
    this.loadContactRequests();

    // Recharger automatiquement les données toutes les 30 secondes
    this.autoReloadInterval = setInterval(() => {
      this.loadDashboard();
      this.loadAllDossiers();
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
    if (this.globalErrorHandler) {
      window.removeEventListener('error', this.globalErrorHandler);
    }
  }

  // ── Loading helpers ─────────────────────────────────────────────────
  private startLoading(): void {
    this._loadingCount++;
  }

  private stopLoading(): void {
    this._loadingCount = Math.max(0, this._loadingCount - 1);
  }

  /**
   * Charge les compteurs de messages et notifications non lus
   */
  loadUnreadCounts(): void {
    this.messagingService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadMessageCount = response?.unreadCount || 0;
      },
      error: () => {
        this.unreadMessageCount = 0;
      }
    });

    this.notificationService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadNotificationCount = response?.unreadCount || 0;
      },
      error: () => {
        this.unreadNotificationCount = 0;
      }
    });
  }

  loadDashboard() {
    this.startLoading();
    this.error = null;
    this.success = null;

    this.agentService.getDashboard().subscribe({
      next: (dashboard) => {
        this.dashboard = dashboard;
        // Le dashboard inclut déjà les dossiers pending et inReview
        this.pendingDossiers = dashboard.pendingDossiers || [];
        this.inReviewDossiers = dashboard.inReviewDossiers || [];
        this.stopLoading();
      },
      error: (error) => {
        this.error = 'Erreur lors du chargement du dashboard: ' + (error.error?.message || error.message);
        this.stopLoading();
        setTimeout(() => this.error = null, 10000);
      }
    });
  }

  loadPendingDossiers() {
    this.startLoading();
    this.error = null;

    this.agentService.getPendingDossiers().subscribe({
      next: (dossiers) => {
        this.pendingDossiers = dossiers;
        this.stopLoading();
      },
      error: () => {
        this.error = 'Erreur lors du chargement des dossiers en attente';
        this.stopLoading();
      }
    });
  }

  loadInReviewDossiers() {
    this.startLoading();
    this.error = null;

    this.agentService.getInReviewDossiers().subscribe({
      next: (dossiers) => {
        this.inReviewDossiers = dossiers;
        this.stopLoading();
      },
      error: () => {
        this.error = 'Erreur lors du chargement des dossiers en révision';
        this.stopLoading();
      }
    });
  }

  loadPendingDocuments() {
    this.startLoading();
    this.error = null;

    this.agentService.getDocumentsPendingVerification().subscribe({
      next: (documents) => {
        this.pendingDocuments = documents;
        this.stopLoading();
      },
      error: () => {
        this.error = 'Erreur lors du chargement des documents en attente';
        this.stopLoading();
      }
    });
  }

  loadInReviewDocuments() {
    this.startLoading();
    this.error = null;

    this.agentService.getDocumentsInReview().subscribe({
      next: (documents) => {
        this.inReviewDocuments = documents;
        this.stopLoading();
      },
      error: () => {
        this.error = 'Erreur lors du chargement des documents en révision';
        this.stopLoading();
      }
    });
  }

  setActiveTab(tab: 'dashboard' | 'dossiers' | 'documents' | 'all-dossiers' | 'in-review' | 'reports') {
    this.activeTab = tab;

    switch (tab) {
      case 'dashboard':
        this.loadDashboard();
        break;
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
      case 'reports':
        // Les rapports sont calculés à partir de allDossiers déjà chargé
        if (this.allDossiers.length === 0) {
          this.loadAllDossiers();
        }
        break;
    }
  }

  getStatusLabel(status: string, rejectionReason?: string): string {
    if (rejectionReason && rejectionReason.trim() !== '') {
      return 'Rejeté';
    }
    switch (status) {
      case 'DRAFT':      return 'Brouillon';
      case 'SUBMITTED':  return 'Soumis';
      case 'IN_REVIEW':  return 'En révision';
      case 'APPROVED':   return 'Approuvé';
      case 'REJECTED':   return 'Rejeté';
      default:           return status;
    }
  }

  getVerificationStatusBadgeClass(status: string): string {
    switch (status) {
      case 'UPLOADED':   return 'badge-warning';
      case 'IN_REVIEW':  return 'badge-info';
      case 'VERIFIED':   return 'badge-success';
      case 'REJECTED':   return 'badge-danger';
      default:           return 'badge-secondary';
    }
  }

  getVerificationStatusLabel(status: string): string {
    switch (status) {
      case 'UPLOADED':   return 'En attente';
      case 'IN_REVIEW':  return 'En révision';
      case 'VERIFIED':   return 'Vérifié';
      case 'REJECTED':   return 'Rejeté';
      default:           return status;
    }
  }

  /**
   * Met un dossier en révision
   */
  reviewDossier(dossierId: string) {
    const dossier = this.allDossiers.find(d => d.id === dossierId)
                 || this.pendingDossiers.find(d => d.id === dossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.dialogService.showDossierReviewConfirm(dossier.dossierNumber).then((result: any) => {
      if (result.confirmed) {
        this.startLoading();
        this.error = null;
        this.success = null;

        this.agentService.reviewDossier(dossierId).subscribe({
          next: () => {
            this.stopLoading();
            this.success = this.messageService.getDossierReviewMessage(dossier.dossierNumber);
            this.loadDashboard();
            this.loadAllDossiers();
            setTimeout(() => this.success = null, 8000);
          },
          error: (error) => {
            this.stopLoading();
            this.error = 'Erreur lors de la mise en révision: ' + (error.error?.message || error.message);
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
    const dossier = this.allDossiers.find(d => d.id === dossierId)
                 || this.inReviewDossiers.find(d => d.id === dossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.dialogService.showDossierApprovalConfirm(dossier.dossierNumber).then(result => {
      if (result.confirmed) {
        this.startLoading();
        this.error = null;
        this.success = null;

        this.agentService.approveDossier(dossierId).subscribe({
          next: () => {
            this.stopLoading();
            this.success = this.messageService.getDossierApprovalMessage(dossier.dossierNumber);
            this.loadDashboard();
            this.loadAllDossiers();
            setTimeout(() => this.success = null, 8000);
          },
          error: (error) => {
            this.stopLoading();
            this.error = 'Erreur lors de l\'approbation: ' + (error.error?.message || error.message);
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

  closeRejectModal() {
    this.showRejectModal = false;
    this.selectedDossierId = null;
    this.rejectReason = '';
  }

  selectQuickReason(reason: string) {
    this.rejectReason = reason;
  }

  onReasonInput() {
    // Validation en temps réel si nécessaire
  }

  canConfirmReject(): boolean {
    return this.rejectReason.trim().length >= 10;
  }

  confirmReject() {
    if (!this.selectedDossierId || !this.canConfirmReject()) return;

    const dossier = this.allDossiers.find(d => d.id === this.selectedDossierId)
                 || this.inReviewDossiers.find(d => d.id === this.selectedDossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.startLoading();
    this.error = null;
    this.success = null;

    this.agentService.rejectDossier(this.selectedDossierId, this.rejectReason.trim()).subscribe({
      next: () => {
        this.stopLoading();
        this.success = this.messageService.getDossierRejectionMessage(dossier.dossierNumber, this.rejectReason.trim());
        this.closeRejectModal();
        this.loadDashboard();
        this.loadAllDossiers();
        setTimeout(() => this.success = null, 10000);
      },
      error: (error) => {
        this.stopLoading();
        this.error = 'Erreur lors du rejet: ' + (error.error?.message || error.message);
        setTimeout(() => this.error = null, 10000);
      }
    });
  }

  viewDossierDetails(dossier: any) {
    this.router.navigate(['/agent/dossier', dossier.id]);
  }

  goBack() {
    this.router.navigate(['/']);
  }

  loadAllDossiers() {
    this.startLoading();
    this.error = null;

    this.agentService.getAllDossiers().subscribe({
      next: (dossiers) => {
        this.allDossiers = dossiers;
        this.processedDossiers = dossiers.filter(d =>
          d.dossierStatus === 'APPROVED' || d.dossierStatus === 'REJECTED'
        );
        this.stopLoading();
      },
      error: () => {
        this.error = 'Erreur lors du chargement de tous les dossiers';
        this.stopLoading();
      }
    });
  }

  removeDossierFromList(dossierId: string) {
    const dossier = this.allDossiers.find(d => d.id === dossierId);
    if (!dossier) {
      this.error = 'Dossier introuvable';
      return;
    }

    this.dialogService.showDossierRemovalConfirm(dossier.dossierNumber).then(result => {
      if (result.confirmed) {
        this.startLoading();
        this.error = null;
        this.success = null;

        this.agentService.deleteDossier(dossierId).subscribe({
          next: () => {
            this.stopLoading();
            this.success = this.messageService.getDossierRemovalMessage(dossier.dossierNumber);
            this.loadAllDossiers();
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.stopLoading();
            this.error = 'Erreur lors du retrait: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 10000);
          }
        });
      }
    });
  }

  isDossierAssignedToMe(dossier: DossierResponse): boolean {
    if (!dossier.assignedAgent) return false;
    const currentUser = this.authService.getCurrentUserValue();
    return currentUser !== null && dossier.assignedAgent.id === currentUser.id;
  }

  canAssignDossier(dossier: DossierResponse): boolean {
    return dossier.dossierStatus === 'SUBMITTED' && !dossier.assignedAgent;
  }

  canProcessDossier(dossier: DossierResponse): boolean {
    return this.isDossierAssignedToMe(dossier) &&
           (dossier.dossierStatus === 'SUBMITTED' || dossier.dossierStatus === 'IN_REVIEW');
  }

  getDossierCardClass(status: string): string {
    switch (status) {
      case 'APPROVED':   return 'approved';
      case 'REJECTED':   return 'rejected';
      case 'SUBMITTED':  return 'submitted';
      case 'IN_REVIEW':  return 'review';
      default:           return 'draft';
    }
  }

  getStatusBadgeClass(status: string, rejectionReason?: string): string {
    if (rejectionReason && rejectionReason.trim() !== '') {
      return 'badge-danger';
    }
    switch (status) {
      case 'APPROVED':   return 'badge-success';
      case 'REJECTED':   return 'badge-danger';
      case 'SUBMITTED':  return 'badge-warning';
      case 'IN_REVIEW':  return 'badge-info';
      default:           return 'badge-secondary';
    }
  }

  // ── Rapports : statistiques calculées ────────────────────────────────

  get reportStats() {
    const total = this.allDossiers.length;
    const approved = this.allDossiers.filter(d => d.dossierStatus === 'APPROVED').length;
    const rejected = this.allDossiers.filter(d => d.dossierStatus === 'REJECTED').length;
    const pending = this.allDossiers.filter(d => d.dossierStatus === 'SUBMITTED').length;
    const inReview = this.allDossiers.filter(d => d.dossierStatus === 'IN_REVIEW').length;
    const draft = this.allDossiers.filter(d => d.dossierStatus === 'DRAFT').length;

    const approvalRate = total > 0 ? Math.round((approved / total) * 100) : 0;
    const rejectionRate = total > 0 ? Math.round((rejected / total) * 100) : 0;
    const processingRate = total > 0 ? Math.round(((approved + rejected) / total) * 100) : 0;

    // Distribution par pays
    const countryMap = new Map<string, number>();
    this.allDossiers.forEach(d => {
      const count = countryMap.get(d.visaCountry) || 0;
      countryMap.set(d.visaCountry, count + 1);
    });
    const countries = Array.from(countryMap.entries())
      .map(([country, count]) => ({
        country,
        count,
        percentage: total > 0 ? Math.round((count / total) * 100) : 0
      }))
      .sort((a, b) => b.count - a.count);

    return {
      total, approved, rejected, pending, inReview, draft,
      approvalRate, rejectionRate, processingRate,
      countries
    };
  }

  // ── Demandes de contact ──────────────────────────────────────────────

  loadContactRequests() {
    this.http.get<any[]>(`${environment.apiUrl}/contact-requests/my-requests`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => this.contactRequests = data || [],
      error: () => this.contactRequests = []
    });
  }

  resolveRequest(cr: any) {
    this.resolvingId = cr.id;
    this.http.patch<any>(`${environment.apiUrl}/contact-requests/${cr.id}/resolve`, {}, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: () => {
        cr.status = 'RESOLVED';
        this.resolvingId = null;
      },
      error: (err) => {
        console.error('Erreur résolution:', err);
        this.resolvingId = null;
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
