import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { AdminService, DossierInfo } from '../../../services/admin.service';
import { DocumentService, DocumentResponse } from '../../../services/document.service';

@Component({
  selector: 'app-admin-dossier-details',
  templateUrl: './dossier-details.html',
  styleUrls: ['./dossier-details.css'],
  imports: [CommonModule],
  standalone: true
})
export class AdminDossierDetailsComponent implements OnInit {
  dossier: DossierInfo | null = null;
  documents: DocumentResponse[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  constructor(
    private adminService: AdminService,
    private documentService: DocumentService,
    private router: Router,
    private route: ActivatedRoute,
    private location: Location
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

    this.adminService.getDossierById(dossierId).subscribe({
      next: (dossier) => {
        this.dossier = dossier;
        this.isLoading = false;
      },
      error: (error) => {
        this.isLoading = false;
        if (error.status === 404) {
          this.error = 'Dossier non trouvé';
        } else {
          this.error = 'Erreur lors du chargement du dossier: ' + (error.error?.message || error.message);
        }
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
   * Retourne à la liste des dossiers
   */
  goBack() {
    this.location.back();
  }

  goToDashboard() {
    this.router.navigate(['/admin']);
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
      case 'UNIVERSITY_ADMISSION':
        return 'fas fa-graduation-cap';
      case 'BANK_STATEMENT':
        return 'fas fa-university';
      case 'INSURANCE':
        return 'fas fa-shield-alt';
      case 'PHOTO':
        return 'fas fa-camera';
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
      case 'UNIVERSITY_ADMISSION':
        return 'Admission universitaire';
      case 'BANK_STATEMENT':
        return 'Relevé bancaire';
      case 'INSURANCE':
        return 'Assurance';
      case 'PHOTO':
        return 'Photo';
      default:
        return type;
    }
  }

  /**
   * Obtient la classe CSS du statut
   */
  getStatusClass(status: string): string {
    switch (status) {
      case 'SUBMITTED':
        return 'submitted';
      case 'IN_REVIEW':
        return 'in-review';
      case 'APPROVED':
        return 'approved';
      case 'REJECTED':
        return 'rejected';
      default:
        return 'submitted';
    }
  }

  /**
   * Obtient le libellé du statut
   */
  getStatusLabel(status: string): string {
    switch (status) {
      case 'SUBMITTED':
        return 'Soumis';
      case 'IN_REVIEW':
        return 'En révision';
      case 'APPROVED':
        return 'Approuvé';
      case 'REJECTED':
        return 'Rejeté';
      default:
        return status;
    }
  }
}
