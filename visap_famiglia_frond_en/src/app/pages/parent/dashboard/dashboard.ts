import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { ParentService, ParentDashboard } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, ParentNavComponent],
  template: `
    <div class="parent-dashboard">
      <app-parent-nav></app-parent-nav>
      
      <div class="dashboard-container">
        <div class="dashboard-header">
          <h1>Tableau de Bord Parent</h1>
          <p>Bienvenue, {{ dashboard?.parentInfo?.firstName }} {{ dashboard?.parentInfo?.lastName }}</p>
        </div>

        <div class="dashboard-content" *ngIf="!isLoading && dashboard">
          <!-- Statistiques -->
          <div class="stats-grid">
            <div class="stat-card" [class.has-notification]="hasNotificationForCard('children')">
              <div class="stat-icon">
                <i class="fas fa-users"></i>
              </div>
              <div class="stat-content">
                <h3>{{ dashboard.statistics.totalChildren || 0 }}</h3>
                <p>Enfants liés</p>
              </div>
              <div class="notification-badge" *ngIf="hasNotificationForCard('children')">
                <i class="fas fa-bell"></i>
              </div>
            </div>
            
            <div class="stat-card" [class.has-notification]="hasNotificationForCard('verified')">
              <div class="stat-icon">
                <i class="fas fa-check-circle"></i>
              </div>
              <div class="stat-content">
                <h3>{{ dashboard.statistics.verifiedLinks || 0 }}</h3>
                <p>Liens vérifiés</p>
              </div>
              <div class="notification-badge" *ngIf="hasNotificationForCard('verified')">
                <i class="fas fa-bell"></i>
              </div>
            </div>
            
            <div class="stat-card" [class.has-notification]="hasNotificationForCard('pending')">
              <div class="stat-icon">
                <i class="fas fa-clock"></i>
              </div>
              <div class="stat-content">
                <h3>{{ dashboard.statistics.pendingLinks || 0 }}</h3>
                <p>En attente</p>
              </div>
              <div class="notification-badge" *ngIf="hasNotificationForCard('pending')">
                <i class="fas fa-bell"></i>
              </div>
            </div>
            
            <div class="stat-card" [class.has-notification]="hasNotificationForCard('dossiers')">
              <div class="stat-icon">
                <i class="fas fa-folder-open"></i>
              </div>
              <div class="stat-content">
                <h3>{{ dashboard.statistics.totalDossiers || 0 }}</h3>
                <p>Dossiers totaux</p>
              </div>
              <div class="notification-badge" *ngIf="hasNotificationForCard('dossiers')">
                <i class="fas fa-bell"></i>
              </div>
            </div>
          </div>

          <!-- Liste des enfants -->
          <div class="children-section">
            <h2>Mes Enfants</h2>
            <div class="children-list" *ngIf="dashboard.children && dashboard.children.length > 0; else noChildren">
              <div class="child-item" *ngFor="let child of dashboard.children">
                <div class="child-name">{{ child.firstName }} {{ child.lastName }}</div>
                <div class="child-email">{{ child.email }}</div>
              </div>
            </div>
            
            <ng-template #noChildren>
              <div class="no-children">
                <i class="fas fa-users"></i>
                <h3>Aucun enfant lié</h3>
                <p>Vous n'avez pas encore d'enfants liés à votre compte.</p>
                <button class="btn-primary" (click)="linkChild()">
                  Lier un enfant
                </button>
              </div>
            </ng-template>
          </div>

        </div>

        <!-- Loading state -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement de votre tableau de bord...</p>
        </div>

        <!-- Error state -->
        <div class="error-state" *ngIf="error">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur de chargement</h3>
          <p>{{ error }}</p>
          <button class="btn-primary" (click)="loadDashboard()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./dashboard.css']
})
export class ParentDashboardComponent implements OnInit {
  dashboard: ParentDashboard | null = null;
  isLoading = true;
  error: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadDashboard();
  }

  loadDashboard() {
    this.isLoading = true;
    this.error = null;

    this.parentService.getParentDashboard().subscribe({
      next: (data) => {
        console.log('Dashboard data received:', data);
        // S'assurer que statistics existe
        if (!data.statistics) {
          console.warn('Statistics missing in dashboard data, initializing defaults');
          data.statistics = {
            totalChildren: 0,
            verifiedLinks: 0,
            pendingLinks: 0,
            totalDossiers: 0,
            activeDossiers: 0
          };
        }
        // S'assurer que children existe
        if (!data.children) {
          data.children = [];
        }
        // S'assurer que notifications existe
        if (!data.notifications) {
          data.notifications = [];
        }
        this.dashboard = data;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du dashboard:', error);
        this.error = 'Impossible de charger votre tableau de bord. Veuillez réessayer.';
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
      case 'PENDING': return 'En attente';
      case 'REJECTED': return 'Rejeté';
      default: return 'Inconnu';
    }
  }

  getDossierStatusClass(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'status-approved';
      case 'rejected': return 'status-rejected';
      case 'in_review': return 'status-review';
      case 'submitted': return 'status-submitted';
      case 'draft': return 'status-draft';
      default: return 'status-unknown';
    }
  }

  getDossierStatusText(status: string): string {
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
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  linkChild() {
    this.router.navigate(['/parent/children/link']);
  }

  hasNotificationForCard(cardType: string): boolean {
    if (!this.dashboard?.notifications || this.dashboard.notifications.length === 0) {
      return false;
    }
    
    // Vérifier s'il y a des notifications non lues pour ce type de carte
    const unreadNotifications = this.dashboard.notifications.filter(n => !n.isRead);
    
    if (unreadNotifications.length === 0) {
      return false;
    }
    
    // Mapper les types de notifications aux cartes
    switch (cardType) {
      case 'verified':
        // Notification quand un lien est vérifié
        return unreadNotifications.some(n => 
          (n.type === 'SYSTEM_ANNOUNCEMENT' || n.type === 'LINK') && 
          (n.message?.toLowerCase().includes('vérifié') || n.title?.toLowerCase().includes('vérifié'))
        );
      case 'children':
        // Notification pour les enfants liés
        return unreadNotifications.some(n => 
          n.type === 'SYSTEM_ANNOUNCEMENT' || n.type === 'LINK'
        );
      case 'pending':
        // Notification pour les liens en attente
        return unreadNotifications.some(n => 
          (n.type === 'SYSTEM_ANNOUNCEMENT' || n.type === 'LINK') && 
          (n.message?.toLowerCase().includes('attente') || n.title?.toLowerCase().includes('attente'))
        );
      case 'dossiers':
        // Notification pour les dossiers
        return unreadNotifications.some(n => 
          n.type === 'DOSSIER' || n.type === 'DOSSIER_SUBMITTED' || 
          n.type === 'DOSSIER_APPROVED' || n.type === 'DOSSIER_REJECTED' ||
          n.type === 'DOSSIER_IN_REVIEW' || n.type === 'DOSSIER_UPDATE'
        );
      default:
        return false;
    }
  }
}
