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
  templateUrl: './dashboard.html',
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
