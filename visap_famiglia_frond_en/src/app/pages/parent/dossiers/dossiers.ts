import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { ParentService } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-dossiers',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ParentNavComponent],
  template: `
    <div class="parent-dossiers">
      <app-parent-nav></app-parent-nav>
      
      <div class="dossiers-container">
        <div class="dossiers-header">
          <h1>Dossiers de Mes Enfants</h1>
          <p>Suivez l'avancement des dossiers de visa de vos enfants</p>
        </div>

        <div class="dossiers-content" *ngIf="!isLoading && !error">
          <!-- Filtres -->
          <div class="filters">
            <div class="filter-group">
              <label for="childFilter">Enfant :</label>
              <select id="childFilter" [(ngModel)]="selectedChild" (change)="filterDossiers()">
                <option value="">Tous les enfants</option>
                <option *ngFor="let child of children" [value]="child.id">
                  {{ child.firstName }} {{ child.lastName }}
                </option>
              </select>
            </div>
            <div class="filter-group">
              <label for="statusFilter">Statut :</label>
              <select id="statusFilter" [(ngModel)]="statusFilter" (change)="filterDossiers()">
                <option value="">Tous les statuts</option>
                <option value="DRAFT">Brouillon</option>
                <option value="SUBMITTED">Soumis</option>
                <option value="IN_REVIEW">En révision</option>
                <option value="APPROVED">Approuvé</option>
                <option value="REJECTED">Rejeté</option>
              </select>
            </div>
          </div>

          <!-- Liste des dossiers -->
          <div class="dossiers-list" *ngIf="filteredDossiers.length > 0; else noDossiers">
            <div class="dossier-card" *ngFor="let dossier of filteredDossiers">
              <div class="dossier-header">
                <div class="dossier-info">
                  <h3>{{ dossier.dossierNumber }}</h3>
                  <p>{{ dossier.visaCountry }}</p>
                </div>
                <div class="dossier-status">
                  <span class="status-badge" [class]="getStatusClass(dossier.status)">
                    {{ getStatusText(dossier.status) }}
                  </span>
                </div>
              </div>
              
              <div class="dossier-details">
                <div class="detail-item">
                  <strong>Enfant :</strong>
                  <span>{{ dossier.childName }}</span>
                </div>
                <div class="detail-item">
                  <strong>Créé le :</strong>
                  <span>{{ formatDate(dossier.createdAt) }}</span>
                </div>
                <div class="detail-item" *ngIf="dossier.submittedAt">
                  <strong>Soumis le :</strong>
                  <span>{{ formatDate(dossier.submittedAt) }}</span>
                </div>
                <div class="detail-item" *ngIf="dossier.rejectionReason">
                  <strong>Raison du rejet :</strong>
                  <span>{{ dossier.rejectionReason }}</span>
                </div>
              </div>
              
              <div class="dossier-actions">
                <button class="btn-primary" (click)="viewDossierDetails(dossier.id)">
                  <i class="fas fa-eye"></i>
                  Voir les détails
                </button>
                <button class="btn-secondary" (click)="viewDossierDocuments(dossier.id)">
                  <i class="fas fa-folder"></i>
                  Documents
                </button>
              </div>
            </div>
          </div>

          <ng-template #noDossiers>
            <div class="no-dossiers">
              <i class="fas fa-folder-open"></i>
              <h3>Aucun dossier trouvé</h3>
              <p *ngIf="selectedChild">Cet enfant n'a pas encore de dossiers.</p>
              <p *ngIf="!selectedChild">Vos enfants n'ont pas encore de dossiers de visa.</p>
            </div>
          </ng-template>
        </div>

        <!-- Loading state -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement des dossiers...</p>
        </div>

        <!-- Error state -->
        <div class="error-state" *ngIf="error">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur de chargement</h3>
          <p>{{ error }}</p>
          <button class="btn-primary" (click)="loadDossiers()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./dossiers.css']
})
export class ParentDossiersComponent implements OnInit {
  dossiers: any[] = [];
  filteredDossiers: any[] = [];
  children: any[] = [];
  selectedChild = '';
  statusFilter = '';
  isLoading = true;
  error: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadDossiers();
  }

  loadDossiers() {
    this.isLoading = true;
    this.error = null;

    // Charger les enfants VERIFIED avec leurs dossiers
    this.parentService.getChildrenWithDossiers().subscribe({
      next: (children) => {
        // Les enfants retournés sont déjà filtrés par VERIFIED côté backend
        this.children = children.map((child: any) => ({
          id: child.id,
          firstName: child.firstName || '',
          lastName: child.lastName || ''
        }));

        // Construire la liste des dossiers avec les noms des enfants
        this.dossiers = [];
        children.forEach((child: any) => {
          if (child.dossiers && Array.isArray(child.dossiers)) {
            child.dossiers.forEach((dossier: any) => {
              this.dossiers.push({
                ...dossier,
                childId: child.id,
                childName: `${child.firstName || ''} ${child.lastName || ''}`.trim() || child.email || 'Enfant'
              });
            });
          }
        });
        
        this.filteredDossiers = [...this.dossiers];
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des dossiers:', error);
        if (error.status === 403) {
          this.error = 'Accès refusé. Vérifiez que votre compte parent est bien activé.';
        } else if (error.status === 404) {
          this.error = 'Aucun profil parent trouvé. Contactez l\'administrateur.';
        } else if (error.status === 0) {
          this.error = 'Serveur inaccessible. Vérifiez que le backend est démarré sur le port 8087.';
        } else {
          this.error = `Impossible de charger les dossiers (${error.status || 'erreur réseau'}). Veuillez réessayer.`;
        }
        this.isLoading = false;
      }
    });
  }

  filterDossiers() {
    this.filteredDossiers = this.dossiers.filter(dossier => {
      const childMatch = !this.selectedChild || dossier.childId.toString() === this.selectedChild.toString();
      const statusMatch = !this.statusFilter || dossier.status === this.statusFilter;
      return childMatch && statusMatch;
    });
  }

  getStatusClass(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'status-approved';
      case 'rejected': return 'status-rejected';
      case 'in_review': return 'status-review';
      case 'submitted': return 'status-submitted';
      case 'draft': return 'status-draft';
      default: return 'status-unknown';
    }
  }

  getStatusText(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'Approuvé';
      case 'rejected': return 'Rejeté';
      case 'in_review': return 'En révision';
      case 'submitted': return 'Soumis';
      case 'draft': return 'Brouillon';
      default: return 'Inconnu';
    }
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  viewDossierDetails(dossierId: string) {
    this.router.navigate(['/parent/dossiers', dossierId]);
  }

  viewDossierDocuments(dossierId: string) {
    this.router.navigate(['/parent/dossiers', dossierId, 'documents']);
  }
}
