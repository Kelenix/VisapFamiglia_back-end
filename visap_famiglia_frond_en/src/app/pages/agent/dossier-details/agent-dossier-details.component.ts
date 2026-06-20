import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterModule } from '@angular/router';
import { AgentService } from '../../../services/agent.service';
import { DocumentService, DocumentResponse } from '../../../services/document.service';
import { AuthService } from '../../../services/auth.service';
import { AgentNavComponent } from '../../../components/agent-nav/agent-nav';

interface DossierInfo {
  id: string;
  dossierNumber: string;
  visaCountry: string;
  dossierStatus: string;
  createdAt: string;
  submittedAt?: string;
  owner: {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
  };
}

@Component({
  selector: 'app-agent-dossier-details',
  templateUrl: './agent-dossier-details.component.html',
  styleUrls: ['./agent-dossier-details.component.css'],
  imports: [CommonModule, FormsModule, RouterModule, AgentNavComponent],
  standalone: true
})
export class AgentDossierDetailsComponent implements OnInit {
  dossier: DossierInfo | null = null;
  documents: DocumentResponse[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  constructor(
    private agentService: AgentService,
    private documentService: DocumentService,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    const dossierId = this.route.snapshot.paramMap.get('id');
    if (dossierId) {
      this.loadDossierDetails(dossierId);
      this.loadDocuments(dossierId);
    }
  }

  /**
   * Charge les détails du dossier
   */
  loadDossierDetails(dossierId: string) {
    this.isLoading = true;
    this.error = null;

    // Utiliser l'API spécifique pour récupérer les détails du dossier
    this.agentService.getDossierDetails(dossierId).subscribe({
      next: (dossier) => {
        this.dossier = dossier;
        this.isLoading = false;
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Dossier non trouvé ou non accessible';
        console.error('Erreur lors du chargement du dossier:', error);
      }
    });
  }

  /**
   * Charge les documents du dossier
   */
  loadDocuments(dossierId: string) {
    this.documentService.getDocumentsByDossier(dossierId).subscribe({
      next: (documents) => {
        this.documents = documents;
        console.log('Documents chargés:', documents);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des documents:', error);
        this.error = 'Erreur lors du chargement des documents: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Télécharge un document individuel
   */
  downloadDocument(document: DocumentResponse) {
    this.isLoading = true;
    this.error = null;

    this.documentService.downloadDocument(document.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = window.document.createElement('a');
        link.href = url;
        link.download = document.originalFilename || document.filename || `document_${document.id}`;
        link.click();
        window.URL.revokeObjectURL(url);
        
        this.isLoading = false;
        this.success = 'Document téléchargé avec succès';
        setTimeout(() => this.success = null, 3000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du téléchargement: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Vérifie un document (approuve)
   */
  verifyDocument(document: DocumentResponse) {
    this.isLoading = true;
    this.error = null;

    this.documentService.verifyDocument(document.id, { status: 'VERIFIED', reason: '' }).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = 'Document vérifié avec succès';
        this.loadDocuments(this.dossier!.id);
        setTimeout(() => this.success = null, 3000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la vérification: ' + (error.error?.message || error.message);
      }
    });
  }

  // Propriétés pour le modal de rejet de document
  showRejectModal = false;
  selectedDocument: DocumentResponse | null = null;
  rejectReason = '';

  // Motifs rapides prédéfinis pour les documents
  quickReasons = [
    'Document illisible ou de mauvaise qualité',
    'Format non conforme aux exigences',
    'Document expiré ou non valide',
    'Informations manquantes ou incomplètes',
    'Document non traduit en italien',
    'Signature ou cachet manquant',
    'Document non officiel ou non certifié'
  ];

  // Propriétés pour le modal de rejet de DOSSIER (remplace window.prompt())
  showDossierRejectModal = false;
  dossierRejectReason = '';

  // Motifs rapides prédéfinis pour les dossiers
  dossierQuickReasons = [
    'Documents requis manquants ou incomplets',
    'Informations incohérentes entre les pièces',
    'Pays de visa non éligible au profil de l\'étudiant',
    'Documents non conformes à la liste officielle',
    'Délai de validité des documents dépassé'
  ];

  /**
   * Ouvre le modal de rejet
   */
  openRejectModal(document: DocumentResponse) {
    this.selectedDocument = document;
    this.rejectReason = '';
    this.showRejectModal = true;
  }

  /**
   * Ferme le modal de rejet
   */
  closeRejectModal() {
    this.showRejectModal = false;
    this.selectedDocument = null;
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
   * Confirme le rejet du document
   */
  confirmReject() {
    if (!this.selectedDocument || !this.canConfirmReject()) return;

    this.isLoading = true;
    this.error = null;

    this.documentService.verifyDocument(this.selectedDocument.id, { 
      status: 'REJECTED', 
      reason: this.rejectReason.trim() 
    }).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = 'Document rejeté avec succès';
        this.closeRejectModal();
        this.loadDocuments(this.dossier!.id);
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du rejet: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Retourne à la liste des dossiers
   */
  goBack() {
    this.router.navigate(['/agent']);
  }

  /**
   * Déconnexion
   */
  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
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
   * Formate la taille d'un fichier
   */
  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }

  /**
   * Obtient l'icône selon le type de document
   */
  getDocumentIcon(type: string): string {
    switch (type) {
      case 'PASSPORT':
        return 'fas fa-passport';
      case 'BIRTH_CERTIFICATE':
        return 'fas fa-certificate';
      case 'LANGUAGE_CERTIFICATE':
        return 'fas fa-language';
      case 'ADMISSION_RIEPILOGO':
        return 'fas fa-graduation-cap';
      case 'BANK_STATEMENTS':
        return 'fas fa-university';
      case 'HEALTH_INSURANCE':
        return 'fas fa-shield-alt';
      case 'ACCOMMODATION_PROOF':
        return 'fas fa-home';
      case 'DIPLOMA':
        return 'fas fa-certificate';
      case 'ACADEMIC_TRANSCRIPT':
        return 'fas fa-scroll';
      case 'FINANCIAL_PROOF':
        return 'fas fa-money-bill-wave';
      case 'RESIDENCE_PROOF':
        return 'fas fa-map-marker-alt';
      case 'MEDICAL_CERTIFICATE':
        return 'fas fa-heartbeat';
      case 'CRIMINAL_RECORD':
        return 'fas fa-gavel';
      default:
        return 'fas fa-file';
    }
  }

  /**
   * Obtient le libellé du type de document
   */
  getDocumentTypeLabel(type: string): string {
    switch (type) {
      case 'PASSPORT':
        return 'Passeport';
      case 'BIRTH_CERTIFICATE':
        return 'Acte de naissance';
      case 'LANGUAGE_CERTIFICATE':
        return 'Certificat de langue';
      case 'ADMISSION_RIEPILOGO':
        return 'Admission universitaire';
      case 'BANK_STATEMENTS':
        return 'Relevé bancaire';
      case 'HEALTH_INSURANCE':
        return 'Assurance maladie';
      case 'ACCOMMODATION_PROOF':
        return 'Justificatif d\'hébergement';
      case 'DIPLOMA':
        return 'Diplôme';
      case 'ACADEMIC_TRANSCRIPT':
        return 'Relevé de notes';
      case 'FINANCIAL_PROOF':
        return 'Justificatif financier';
      case 'RESIDENCE_PROOF':
        return 'Justificatif de domicile';
      case 'MEDICAL_CERTIFICATE':
        return 'Certificat médical';
      case 'CRIMINAL_RECORD':
        return 'Casier judiciaire';
      default:
        return type;
    }
  }

  /**
   * Obtient la classe CSS du statut de vérification
   */
  getVerificationStatusClass(status: string): string {
    switch (status) {
      case 'UPLOADED':
        return 'uploaded';
      case 'IN_REVIEW':
        return 'in-review';
      case 'VERIFIED':
        return 'verified';
      case 'REJECTED':
        return 'rejected';
      default:
        return 'uploaded';
    }
  }

  /**
   * Obtient le libellé du statut de vérification
   */
  getVerificationStatusLabel(status: string): string {
    switch (status) {
      case 'UPLOADED':
        return 'Uploadé';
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
   * Approuve un dossier
   */
  approveDossier() {
    if (!this.dossier) return;
    
    this.isLoading = true;
    this.error = null;
    
    this.agentService.approveDossier(this.dossier.id).subscribe({
      next: (response) => {
        this.success = 'Dossier approuvé avec succès !';
        this.isLoading = false;
        // Recharger les détails du dossier
        this.loadDossierDetails(this.dossier!.id);
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.error = 'Erreur lors de l\'approbation: ' + (error.error?.message || error.message);
        this.isLoading = false;
        setTimeout(() => this.error = null, 10000);
      }
    });
  }

  /**
   * Ouvre le modal de rejet de dossier (remplace l'ancien window.prompt())
   */
  rejectDossier() {
    if (!this.dossier) return;
    this.dossierRejectReason = '';
    this.showDossierRejectModal = true;
  }

  /** Ferme le modal de rejet de dossier. */
  closeDossierRejectModal() {
    this.showDossierRejectModal = false;
    this.dossierRejectReason = '';
  }

  /** Sélectionne un motif rapide pour le dossier. */
  selectDossierQuickReason(reason: string) {
    this.dossierRejectReason = reason;
  }

  /** Indique si le rejet du dossier peut être confirmé (10 caractères min). */
  canConfirmDossierReject(): boolean {
    return this.dossierRejectReason.trim().length >= 10;
  }

  /** Confirme le rejet du dossier via l'API. */
  confirmDossierReject() {
    if (!this.dossier || !this.canConfirmDossierReject()) return;

    this.isLoading = true;
    this.error = null;

    this.agentService.rejectDossier(this.dossier.id, this.dossierRejectReason.trim()).subscribe({
      next: () => {
        this.success = 'Dossier rejeté avec succès !';
        this.isLoading = false;
        this.closeDossierRejectModal();
        this.loadDossierDetails(this.dossier!.id);
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.error = 'Erreur lors du rejet: ' + (error.error?.message || error.message);
        this.isLoading = false;
        setTimeout(() => this.error = null, 10000);
      }
    });
  }
}
