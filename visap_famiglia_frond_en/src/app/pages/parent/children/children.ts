import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { ParentService } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-children',
  standalone: true,
  imports: [CommonModule, RouterModule, ParentNavComponent],
  template: `
    <div class="parent-children">
      <app-parent-nav></app-parent-nav>
      
      <div class="children-container">
        <div class="children-header">
          <h1>Mes Enfants</h1>
          <p>Gérez les liens avec vos enfants et suivez leurs dossiers</p>
          <button class="btn-primary" (click)="linkNewChild()">
            <i class="fas fa-plus"></i>
            Lier un nouvel enfant
          </button>
        </div>

        <div class="children-content" *ngIf="!isLoading">
          <!-- Liens existants -->
          <div class="links-section" *ngIf="parentLinks.length > 0">
            <h2>Liens existants</h2>
            <div class="links-grid">
              <div class="link-card" *ngFor="let link of parentLinks">
                <div class="link-header">
                  <div class="link-info">
                    <h3>{{ getChildName(link) }}</h3>
                    <p>{{ link.child?.email || 'Email non disponible' }}</p>
                    <p class="link-date">Lien créé le {{ formatDate(link.verifiedAt || '') }}</p>
                  </div>
                  <div class="link-status">
                    <span class="status-badge" [class]="getStatusClass(link.status)">
                      {{ getStatusText(link.status) }}
                    </span>
                  </div>
                </div>
                
                <div class="link-actions">
                  <button class="btn-primary" (click)="viewChildDetails(link.childId)">
                    <i class="fas fa-eye"></i>
                    Voir les détails
                  </button>
                  <button class="btn-secondary" (click)="viewChildDossiers(link.childId)">
                    <i class="fas fa-folder"></i>
                    Voir les dossiers
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- État vide -->
          <div class="no-links" *ngIf="parentLinks.length === 0">
            <div class="no-links-content">
              <i class="fas fa-users"></i>
              <h3>Aucun enfant lié</h3>
              <p>Vous n'avez pas encore d'enfants liés à votre compte.</p>
              <p>Commencez par lier un enfant en utilisant son email.</p>
              <button class="btn-primary" (click)="linkNewChild()">
                <i class="fas fa-plus"></i>
                Lier un enfant
              </button>
            </div>
          </div>
        </div>

        <!-- Loading state -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement de vos liens...</p>
        </div>

        <!-- Error state -->
        <div class="error-state" *ngIf="error">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur de chargement</h3>
          <p>{{ error }}</p>
          <button class="btn-primary" (click)="loadLinks()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./children.css']
})
export class ParentChildrenComponent implements OnInit {
  parentLinks: any[] = [];
  isLoading = true;
  error: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadLinks();
  }

  loadLinks() {
    this.isLoading = true;
    this.error = null;

    this.parentService.getMyParentLinks().subscribe({
      next: (links) => {
        this.parentLinks = links;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des liens:', error);
        this.error = 'Impossible de charger vos liens. Veuillez réessayer.';
        this.isLoading = false;
      }
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'VERIFIED': return 'status-verified';
      case 'PENDING': return 'status-pending';
      case 'REJECTED': return 'status-rejected';
      default: return 'status-unknown';
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'VERIFIED': return 'Vérifié';
      case 'PENDING': return 'En attente de vérification';
      case 'REJECTED': return 'Rejeté';
      default: return 'Inconnu';
    }
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'Non spécifié';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  }

  /**
   * Retourne le nom complet de l'enfant ou un identifiant par défaut
   */
  getChildName(link: any): string {
    if (link.child && link.child.firstName && link.child.lastName) {
      return `${link.child.firstName} ${link.child.lastName}`;
    }
    if (link.child && link.child.firstName) {
      return link.child.firstName;
    }
    if (link.child && link.child.email) {
      return link.child.email;
    }
    // Fallback si aucune information n'est disponible
    return `Enfant #${link.childId}`;
  }

  linkNewChild() {
    this.router.navigate(['/parent/children/link']);
  }

  viewChildDetails(childId: number) {
    this.router.navigate(['/parent/dossiers'], { queryParams: { childId } });
  }

  viewChildDossiers(childId: number) {
    this.router.navigate(['/parent/dossiers'], { queryParams: { childId } });
  }
}
