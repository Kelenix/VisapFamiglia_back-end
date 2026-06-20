import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { DossierService } from '../../../services/dossier.service';
import { DocumentService, DocumentResponse } from '../../../services/document.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-dossier-detail',
  standalone: true,
  imports: [CommonModule, RouterModule, ParentNavComponent],
  templateUrl: './dossier-detail.html',
  styleUrls: ['./dossier-detail.css']
})
export class ParentDossierDetailComponent implements OnInit {
  dossier: any = null;
  documents: DocumentResponse[] = [];
  isLoading = true;
  isLoadingDocs = false;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private dossierService: DossierService,
    private documentService: DocumentService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadDossier(id);
    } else {
      this.error = 'Identifiant du dossier manquant.';
      this.isLoading = false;
    }
  }

  loadDossier(id: string) {
    this.isLoading = true;
    this.error = null;

    this.dossierService.getDossierById(id).subscribe({
      next: (dossier) => {
        this.dossier = dossier;
        this.isLoading = false;
        this.loadDocuments(id);
      },
      error: (err) => {
        this.isLoading = false;
        if (err.status === 403) {
          this.error = 'Accès refusé. Vous n\'avez pas accès à ce dossier.';
        } else if (err.status === 404) {
          this.error = 'Dossier introuvable.';
        } else {
          this.error = 'Impossible de charger le dossier. Veuillez réessayer.';
        }
      }
    });
  }

  loadDocuments(dossierId: string) {
    this.isLoadingDocs = true;
    this.documentService.getDocumentsByDossier(dossierId).subscribe({
      next: (docs) => {
        this.documents = docs || [];
        this.isLoadingDocs = false;
      },
      error: () => {
        this.documents = [];
        this.isLoadingDocs = false;
      }
    });
  }

  goBack() {
    this.router.navigate(['/parent/dossiers']);
  }

  getChildName(): string {
    if (!this.dossier?.owner) return 'l\'étudiant';
    return `${this.dossier.owner.firstName || ''} ${this.dossier.owner.lastName || ''}`.trim() || this.dossier.owner.email;
  }

  getStatusClass(status: string): string {
    switch ((status || '').toUpperCase()) {
      case 'APPROVED': return 'status-approved';
      case 'REJECTED': return 'status-rejected';
      case 'IN_REVIEW': return 'status-review';
      case 'SUBMITTED': return 'status-submitted';
      case 'DRAFT': return 'status-draft';
      default: return 'status-draft';
    }
  }

  getStatusIcon(status: string): string {
    switch ((status || '').toUpperCase()) {
      case 'APPROVED': return 'fa-check-circle';
      case 'REJECTED': return 'fa-times-circle';
      case 'IN_REVIEW': return 'fa-search';
      case 'SUBMITTED': return 'fa-paper-plane';
      default: return 'fa-edit';
    }
  }

  getStatusText(status: string): string {
    switch ((status || '').toUpperCase()) {
      case 'APPROVED': return 'Approuvé';
      case 'REJECTED': return 'Rejeté';
      case 'IN_REVIEW': return 'En révision';
      case 'SUBMITTED': return 'Soumis';
      case 'DRAFT': return 'Brouillon';
      default: return 'Inconnu';
    }
  }

  isStepDone(step: string): boolean {
    const order = ['DRAFT', 'SUBMITTED', 'IN_REVIEW', 'APPROVED', 'REJECTED'];
    const current = (this.dossier?.status || this.dossier?.dossierStatus || '').toUpperCase();
    const currentIdx = order.indexOf(current);
    const stepIdx = order.indexOf(step);
    if (step === 'REJECTED') return current === 'REJECTED';
    if (step === 'APPROVED') return current === 'APPROVED';
    return currentIdx >= stepIdx && currentIdx !== -1;
  }

  formatDate(dateStr: string): string {
    if (!dateStr) return '—';
    try {
      return new Date(dateStr).toLocaleDateString('fr-FR', {
        year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit'
      });
    } catch { return dateStr; }
  }

  formatSize(bytes: number): string {
    if (!bytes) return '';
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  }

  getDocTypeName(type: string): string {
    const types: { [k: string]: string } = {
      PASSPORT: 'Passeport', BIRTH_CERTIFICATE: 'Acte de naissance',
      LANGUAGE_CERTIFICATE: 'Certificat de langue', DIPLOMA: 'Diplôme',
      ADMISSION_RIEPILOGO: 'Préinscription universitaire',
      HEALTH_INSURANCE: 'Assurance santé', ACCOMMODATION_PROOF: 'Hébergement',
      BANK_STATEMENTS: 'Relevés bancaires', FINANCIAL_PROOF: 'Justificatifs financiers',
      ACADEMIC_TRANSCRIPT: 'Relevés académiques', RESIDENCE_PROOF: 'Justificatif domicile',
      MEDICAL_CERTIFICATE: 'Certificat médical', CRIMINAL_RECORD: 'Casier judiciaire',
      VISA_SUPPORTING_DOC: 'Document support visa'
    };
    return types[type] || type;
  }

  getDocStatusClass(status: string): string {
    switch (status) {
      case 'VERIFIED': return 'doc-verified';
      case 'REJECTED': return 'doc-rejected';
      default: return 'doc-pending';
    }
  }

  getDocStatusText(status: string): string {
    switch (status) {
      case 'VERIFIED': return 'Vérifié';
      case 'REJECTED': return 'Rejeté';
      default: return 'En attente';
    }
  }
}
