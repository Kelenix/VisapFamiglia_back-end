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
  template: `
    <div class="parent-dossier-detail">
      <app-parent-nav></app-parent-nav>

      <div class="detail-container">

        <!-- Loading -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement du dossier...</p>
        </div>

        <!-- Erreur -->
        <div class="error-state" *ngIf="error && !isLoading">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Impossible de charger le dossier</h3>
          <p>{{ error }}</p>
          <button class="btn btn-primary" (click)="goBack()">
            <i class="fas fa-arrow-left"></i> Retour
          </button>
        </div>

        <ng-container *ngIf="!isLoading && dossier">
          <!-- En-tête -->
          <div class="page-header">
            <div class="page-header-content">
              <div class="breadcrumb">
                <span (click)="goBack()" class="breadcrumb-link">
                  <i class="fas fa-arrow-left"></i> Dossiers
                </span>
                <span class="breadcrumb-sep">/</span>
                <span>{{ dossier.dossierNumber }}</span>
              </div>
              <h1>
                <i class="fas fa-folder-open"></i>
                Dossier {{ dossier.dossierNumber }}
              </h1>
              <p>Suivi du dossier de visa de <strong>{{ getChildName() }}</strong></p>
            </div>
            <div class="page-header-actions">
              <span class="status-badge" [class]="getStatusClass(dossier.status || dossier.dossierStatus)">
                <i class="fas" [class]="getStatusIcon(dossier.status || dossier.dossierStatus)"></i>
                {{ getStatusText(dossier.status || dossier.dossierStatus) }}
              </span>
            </div>
          </div>

          <!-- Info dossier -->
          <div class="info-section">
            <h2>Informations du dossier</h2>
            <div class="info-grid">
              <div class="info-item">
                <label>Numéro</label>
                <span>{{ dossier.dossierNumber }}</span>
              </div>
              <div class="info-item">
                <label>Pays de destination</label>
                <span><i class="fas fa-globe"></i> {{ dossier.visaCountry || 'Non spécifié' }}</span>
              </div>
              <div class="info-item">
                <label>Statut</label>
                <span class="status-badge" [class]="getStatusClass(dossier.status || dossier.dossierStatus)">
                  {{ getStatusText(dossier.status || dossier.dossierStatus) }}
                </span>
              </div>
              <div class="info-item">
                <label>Créé le</label>
                <span>{{ formatDate(dossier.createdAt) }}</span>
              </div>
              <div class="info-item" *ngIf="dossier.submittedAt">
                <label>Soumis le</label>
                <span>{{ formatDate(dossier.submittedAt) }}</span>
              </div>
              <div class="info-item" *ngIf="dossier.rejectionReason">
                <label>Raison du rejet</label>
                <span class="rejection-reason">{{ dossier.rejectionReason }}</span>
              </div>
            </div>
          </div>

          <!-- Enfant -->
          <div class="info-section" *ngIf="dossier.owner">
            <h2>Étudiant concerné</h2>
            <div class="student-card">
              <div class="student-avatar">
                {{ (dossier.owner.firstName?.charAt(0) || '?').toUpperCase() }}{{ (dossier.owner.lastName?.charAt(0) || '').toUpperCase() }}
              </div>
              <div>
                <strong>{{ dossier.owner.firstName }} {{ dossier.owner.lastName }}</strong>
                <p>{{ dossier.owner.email }}</p>
              </div>
            </div>
          </div>

          <!-- Documents -->
          <div class="info-section">
            <h2>
              Documents
              <span class="doc-count">{{ documents.length }} document{{ documents.length !== 1 ? 's' : '' }}</span>
            </h2>

            <div class="loading-docs" *ngIf="isLoadingDocs">
              <i class="fas fa-spinner fa-spin"></i> Chargement des documents...
            </div>

            <div class="docs-grid" *ngIf="!isLoadingDocs && documents.length > 0">
              <div class="doc-card" *ngFor="let doc of documents">
                <div class="doc-icon">
                  <i class="fas fa-file-pdf" *ngIf="doc.contentType === 'application/pdf'"></i>
                  <i class="fas fa-image" *ngIf="doc.contentType?.startsWith('image/')"></i>
                  <i class="fas fa-file" *ngIf="!doc.contentType?.startsWith('image/') && doc.contentType !== 'application/pdf'"></i>
                </div>
                <div class="doc-info">
                  <span class="doc-name">{{ doc.originalFilename || doc.filename }}</span>
                  <span class="doc-type">{{ getDocTypeName(doc.type) }}</span>
                  <span class="doc-size">{{ formatSize(doc.sizeBytes) }}</span>
                </div>
                <div class="doc-status" [class]="getDocStatusClass(doc.verificationStatus || '')">
                  {{ getDocStatusText(doc.verificationStatus || '') }}
                </div>
              </div>
            </div>

            <div class="empty-docs" *ngIf="!isLoadingDocs && documents.length === 0">
              <i class="fas fa-folder-open"></i>
              <p>Aucun document dans ce dossier.</p>
            </div>
          </div>

          <!-- Progression -->
          <div class="info-section progress-section">
            <h2>Progression du dossier</h2>
            <div class="progress-steps">
              <div class="progress-step" [class.done]="isStepDone('DRAFT')">
                <div class="step-dot"><i class="fas fa-check" *ngIf="isStepDone('DRAFT')"></i></div>
                <span>Créé</span>
              </div>
              <div class="progress-line" [class.done]="isStepDone('SUBMITTED')"></div>
              <div class="progress-step" [class.done]="isStepDone('SUBMITTED')">
                <div class="step-dot"><i class="fas fa-check" *ngIf="isStepDone('SUBMITTED')"></i></div>
                <span>Soumis</span>
              </div>
              <div class="progress-line" [class.done]="isStepDone('IN_REVIEW')"></div>
              <div class="progress-step" [class.done]="isStepDone('IN_REVIEW')">
                <div class="step-dot"><i class="fas fa-check" *ngIf="isStepDone('IN_REVIEW')"></i></div>
                <span>En révision</span>
              </div>
              <div class="progress-line" [class.done]="isStepDone('APPROVED') || isStepDone('REJECTED')"></div>
              <div class="progress-step" [class.done]="isStepDone('APPROVED')" [class.rejected]="isStepDone('REJECTED')">
                <div class="step-dot">
                  <i class="fas fa-check" *ngIf="isStepDone('APPROVED')"></i>
                  <i class="fas fa-times" *ngIf="isStepDone('REJECTED')"></i>
                </div>
                <span>{{ isStepDone('REJECTED') ? 'Rejeté' : 'Approuvé' }}</span>
              </div>
            </div>
          </div>

        </ng-container>
      </div>
    </div>
  `,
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
