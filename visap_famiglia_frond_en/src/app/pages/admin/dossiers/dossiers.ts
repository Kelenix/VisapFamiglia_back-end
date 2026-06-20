import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AdminService, DossierInfo } from '../../../services/admin.service';
import { DocumentService } from '../../../services/document.service';
import { DialogService } from '../../../services/dialog.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-admin-dossiers',
  templateUrl: './dossiers.html',
  styleUrls: ['./dossiers.css'],
  imports: [CommonModule, FormsModule],
  standalone: true
})
export class AdminDossiersComponent implements OnInit {
  dossiers: DossierInfo[] = [];
  filteredDossiers: DossierInfo[] = [];
  selectedStatus = 'SUBMITTED';
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  selectedDossier: DossierInfo | null = null;
  showRejectModal = false;
  rejectReason = '';

  // Statistiques
  stats = {
    total: 0,
    submitted: 0,
    inReview: 0,
    approved: 0,
    rejected: 0
  };

  statusOptions = [
    { value: 'SUBMITTED', label: 'Soumis', color: 'primary' },
    { value: 'IN_REVIEW', label: 'En révision', color: 'warning' },
    { value: 'APPROVED', label: 'Approuvé', color: 'success' },
    { value: 'REJECTED', label: 'Rejeté', color: 'danger' }
  ];

  constructor(
    private adminService: AdminService,
    private documentService: DocumentService,
    private router: Router,
    private dialogService: DialogService
  ) {}

  ngOnInit() {
    this.testAdminAccess();
    this.loadDossiers(); // computeStats() est appelé dans le callback de loadDossiers
  }

  /**
   * Teste l'accès admin et affiche les informations de l'utilisateur
   */
  testAdminAccess() {
    console.log('=== DEBUG: Test de l\'accès admin ===');
    this.adminService.getUserInfo().subscribe({
      next: (userInfo) => {
        console.log('=== DEBUG: Informations utilisateur:', userInfo);
        console.log('=== DEBUG: Email:', userInfo.email);
        console.log('=== DEBUG: Rôles:', userInfo.roles);
        console.log('=== DEBUG: Est admin:', userInfo.isAdmin);
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du test d\'accès admin:', error);
        this.error = 'Erreur d\'accès admin: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Charge tous les dossiers et recalcule les statistiques localement.
   * Une seule requête HTTP au lieu de deux.
   */
  loadDossiers() {
    this.isLoading = true;
    this.error = null;

    this.adminService.getAllDossiers().subscribe({
      next: (dossiers) => {
        this.dossiers = dossiers;
        this.computeStats();
        this.filterDossiers();
        this.isLoading = false;
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement des dossiers: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Recalcule les statistiques depuis la liste locale (pas d'appel HTTP).
   */
  loadStats() {
    this.computeStats();
  }

  private computeStats() {
    this.stats.total = this.dossiers.length;
    this.stats.submitted = this.dossiers.filter(d => d.dossierStatus === 'SUBMITTED').length;
    this.stats.inReview = this.dossiers.filter(d => d.dossierStatus === 'IN_REVIEW').length;
    this.stats.approved = this.dossiers.filter(d => d.dossierStatus === 'APPROVED').length;
    this.stats.rejected = this.dossiers.filter(d => d.dossierStatus === 'REJECTED').length;
  }

  /**
   * Filtre les dossiers par statut
   */
  filterDossiers() {
    if (this.selectedStatus === 'ALL') {
      this.filteredDossiers = this.dossiers;
    } else {
      this.filteredDossiers = this.dossiers.filter(d => d.dossierStatus === this.selectedStatus);
    }
  }

  /**
   * Change le filtre de statut
   */
  onStatusChange() {
    this.filterDossiers();
  }

  /**
   * Obtient la classe CSS pour le statut
   */
  getStatusClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      'SUBMITTED': 'status-submitted',
      'IN_REVIEW': 'status-review',
      'APPROVED': 'status-approved',
      'REJECTED': 'status-rejected'
    };
    return statusClasses[status] || 'status-default';
  }

  /**
   * Obtient le label du statut
   */
  getStatusLabel(status: string): string {
    const statusLabels: { [key: string]: string } = {
      'SUBMITTED': 'Soumis',
      'IN_REVIEW': 'En révision',
      'APPROVED': 'Approuvé',
      'REJECTED': 'Rejeté'
    };
    return statusLabels[status] || status;
  }

  /**
   * Obtient la couleur du statut
   */
  getStatusColor(status: string): string {
    const statusColors: { [key: string]: string } = {
      'SUBMITTED': '#007bff',
      'IN_REVIEW': '#ffc107',
      'APPROVED': '#28a745',
      'REJECTED': '#dc3545'
    };
    return statusColors[status] || '#6c757d';
  }

  /**
   * Vérifie si un dossier peut être approuvé
   */
  canApprove(dossier: DossierInfo): boolean {
    return dossier.dossierStatus === 'SUBMITTED' || dossier.dossierStatus === 'IN_REVIEW';
  }

  /**
   * Vérifie si un dossier peut être rejeté
   */
  canReject(dossier: DossierInfo): boolean {
    return dossier.dossierStatus === 'SUBMITTED' || dossier.dossierStatus === 'IN_REVIEW';
  }

  /**
   * Vérifie si un dossier peut être mis en révision
   */
  canReview(dossier: DossierInfo): boolean {
    return dossier.dossierStatus === 'SUBMITTED';
  }

  /**
   * Vérifie si un dossier peut être supprimé
   */
  canDelete(dossier: DossierInfo): boolean {
    return dossier.dossierStatus === 'DRAFT' || dossier.dossierStatus === 'REJECTED';
  }

  /**
   * Approuve un dossier
   */
  approveDossier(dossier: DossierInfo) {
    if (!this.canApprove(dossier)) {
      this.error = 'Ce dossier ne peut pas être approuvé';
      return;
    }

    this.isLoading = true;
    this.error = null;

    this.adminService.approveDossier(dossier.id).subscribe({
      next: (response) => {
        console.log('Dossier approuvé:', response);
        dossier.dossierStatus = 'APPROVED';
        this.isLoading = false;
        this.success = 'Dossier approuvé avec succès';
        this.loadStats();
        
        setTimeout(() => {
          this.success = null;
        }, 3000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de l\'approbation: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Ouvre le modal de rejet
   */
  openRejectModal(dossier: DossierInfo) {
    if (!this.canReject(dossier)) {
      this.error = 'Ce dossier ne peut pas être rejeté';
      return;
    }

    this.selectedDossier = dossier;
    this.showRejectModal = true;
    this.rejectReason = '';
  }

  /**
   * Ferme le modal de rejet
   */
  closeRejectModal() {
    this.showRejectModal = false;
    this.selectedDossier = null;
    this.rejectReason = '';
  }

  /**
   * Rejette un dossier
   */
  rejectDossier() {
    if (!this.selectedDossier || !this.rejectReason.trim()) {
      this.error = 'Veuillez fournir une raison pour le rejet';
      return;
    }

    this.isLoading = true;
    this.error = null;

    this.adminService.rejectDossier(this.selectedDossier.id, this.rejectReason).subscribe({
      next: (response) => {
        console.log('Dossier rejeté:', response);
        this.selectedDossier!.dossierStatus = 'REJECTED';
        this.isLoading = false;
        this.success = 'Dossier rejeté avec succès';
        this.closeRejectModal();
        this.loadStats();
        
        setTimeout(() => {
          this.success = null;
        }, 3000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du rejet: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Met un dossier en révision
   */
  reviewDossier(dossier: DossierInfo) {
    if (!this.canReview(dossier)) {
      this.error = 'Ce dossier ne peut pas être mis en révision';
      return;
    }

    this.isLoading = true;
    this.error = null;

    this.adminService.reviewDossier(dossier.id).subscribe({
      next: (response) => {
        console.log('Dossier mis en révision:', response);
        dossier.dossierStatus = 'IN_REVIEW';
        this.isLoading = false;
        this.success = 'Dossier mis en révision avec succès';
        this.loadStats();
        
        setTimeout(() => {
          this.success = null;
        }, 3000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la mise en révision: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Formate une date
   */
  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  /**
   * Télécharge un document
   */
  downloadDocument(documentId: string, filename: string) {
    this.documentService.downloadDocument(documentId).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = window.document.createElement('a');
        link.href = url;
        link.download = filename;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (error) => {
        console.error('Erreur lors du téléchargement:', error);
        this.error = 'Erreur lors du téléchargement du document';
      }
    });
  }

  /**
   * Affiche les détails d'un dossier
   */
  viewDossierDetails(dossier: DossierInfo) {
    // Naviguer vers la page de détails du dossier
    this.router.navigate(['/admin/dossiers', dossier.id]);
  }

  /**
   * Télécharge tous les documents d'un dossier
   */
  downloadDossierDocuments(dossier: DossierInfo) {
    this.isLoading = true;
    this.error = null;

    // Récupérer la liste des documents du dossier
    this.documentService.getDocumentsByDossier(dossier.id).subscribe({
      next: (documents) => {
        console.log('Documents du dossier:', documents);
        
        if (documents.length === 0) {
          this.error = 'Aucun document trouvé pour ce dossier';
          this.isLoading = false;
          return;
        }

        // Télécharger chaque document
        let downloadCount = 0;
        documents.forEach((document, index) => {
          this.documentService.downloadDocument(document.id).subscribe({
            next: (blob) => {
              const url = window.URL.createObjectURL(blob);
              const link = window.document.createElement('a');
              link.href = url;
              link.download = document.originalFilename || `document_${index + 1}`;
              link.click();
              window.URL.revokeObjectURL(url);
              
              downloadCount++;
              if (downloadCount === documents.length) {
                this.isLoading = false;
                this.success = `${documents.length} document(s) téléchargé(s) avec succès`;
                setTimeout(() => this.success = null, 3000);
              }
            },
            error: (error) => {
              console.error('Erreur lors du téléchargement du document:', error);
              downloadCount++;
              if (downloadCount === documents.length) {
                this.isLoading = false;
                this.error = 'Erreur lors du téléchargement de certains documents';
              }
            }
          });
        });
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la récupération des documents: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Supprime un dossier
   */
  deleteDossier(dossier: DossierInfo) {
    if (!this.canDelete(dossier)) {
      this.error = 'Ce dossier ne peut pas être supprimé';
      return;
    }

    this.dialogService.showDossierDeletionConfirm(dossier.dossierNumber, dossier.dossierStatus).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;

        this.adminService.deleteDossier(dossier.id).subscribe({
          next: (response) => {
            console.log('Dossier supprimé:', response);
            this.isLoading = false;
            this.success = 'Dossier supprimé avec succès';
            this.loadDossiers(); // Recharger la liste
            this.loadStats(); // Recharger les statistiques
            
            setTimeout(() => {
              this.success = null;
            }, 3000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = 'Erreur lors de la suppression: ' + (error.error?.message || error.message);
          }
        });
      }
    });
  }

  goToDashboard() {
    this.router.navigate(['/admin']);
  }

  exportExcel() {
    window.open(`${environment.apiUrl}/admin/dossiers/export?format=excel&status=${this.selectedStatus}`, '_blank');
  }

  exportCsv() {
    window.open(`${environment.apiUrl}/admin/dossiers/export?format=csv&status=${this.selectedStatus}`, '_blank');
  }
}
