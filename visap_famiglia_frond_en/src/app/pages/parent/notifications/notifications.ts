import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { ParentService } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-notifications',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ParentNavComponent],
  template: `
    <div class="parent-notifications">
      <app-parent-nav></app-parent-nav>
      
      <div class="notifications-container">
        <div class="notifications-header">
          <h1>Mes Notifications</h1>
          <p>Restez informé des dernières activités concernant vos enfants</p>
          <div class="header-actions">
            <button class="btn-secondary" (click)="markAllAsRead()" [disabled]="isLoading">
              <i class="fas fa-check-double"></i>
              Tout marquer comme lu
            </button>
            <button class="btn-primary" (click)="refreshNotifications()" [disabled]="isLoading">
              <i class="fas fa-sync-alt" [class.fa-spin]="isLoading"></i>
              Actualiser
            </button>
          </div>
        </div>

        <div class="notifications-content" *ngIf="!isLoading">
          <!-- Filtres -->
          <div class="filters">
            <div class="filter-group">
              <label for="statusFilter">Statut :</label>
              <select id="statusFilter" [(ngModel)]="statusFilter" (change)="filterNotifications()">
                <option value="all">Toutes</option>
                <option value="unread">Non lues</option>
                <option value="read">Lues</option>
              </select>
            </div>
            <div class="filter-group">
              <label for="typeFilter">Type :</label>
              <select id="typeFilter" [(ngModel)]="typeFilter" (change)="filterNotifications()">
                <option value="all">Tous</option>
                <option value="DOSSIER">Dossiers</option>
                <option value="LINK">Liens</option>
                <option value="SYSTEM">Système</option>
              </select>
            </div>
          </div>

          <!-- Liste des notifications -->
          <div class="notifications-list" *ngIf="filteredNotifications.length > 0; else noNotifications">
            <div class="notification-item" 
                 *ngFor="let notification of filteredNotifications"
                 [class.unread]="!notification.isRead"
                 (click)="markAsRead(notification.id)">
              <div class="notification-icon">
                <i [class]="getNotificationIcon(notification.type)"></i>
              </div>
              <div class="notification-content">
                <div class="notification-header">
                  <h4>{{ notification.title }}</h4>
                  <span class="notification-time">{{ formatDate(notification.createdAt) }}</span>
                </div>
                <p class="notification-message">{{ notification.message }}</p>
                <div class="notification-meta">
                  <span class="notification-type">{{ getTypeLabel(notification.type) }}</span>
                  <span class="notification-status" *ngIf="!notification.isRead">
                    <i class="fas fa-circle"></i>
                    Non lu
                  </span>
                </div>
              </div>
              <div class="notification-actions">
                <button class="btn-icon" (click)="markAsRead(notification.id)" *ngIf="!notification.isRead">
                  <i class="fas fa-check"></i>
                </button>
                <button class="btn-icon" (click)="deleteNotification(notification.id)">
                  <i class="fas fa-trash"></i>
                </button>
              </div>
            </div>
          </div>

          <ng-template #noNotifications>
            <div class="no-notifications">
              <i class="fas fa-bell-slash"></i>
              <h3>Aucune notification</h3>
              <p *ngIf="statusFilter === 'unread'">Vous n'avez pas de notifications non lues.</p>
              <p *ngIf="statusFilter === 'read'">Vous n'avez pas de notifications lues.</p>
              <p *ngIf="statusFilter === 'all'">Vous n'avez pas encore de notifications.</p>
            </div>
          </ng-template>
        </div>

        <!-- Loading state -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement de vos notifications...</p>
        </div>

        <!-- Error state -->
        <div class="error-state" *ngIf="error">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur de chargement</h3>
          <p>{{ error }}</p>
          <button class="btn-primary" (click)="loadNotifications()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./notifications.css']
})
export class ParentNotificationsComponent implements OnInit {
  notifications: any[] = [];
  filteredNotifications: any[] = [];
  isLoading = true;
  error: string | null = null;
  statusFilter = 'all';
  typeFilter = 'all';

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadNotifications();
  }

  loadNotifications() {
    this.isLoading = true;
    this.error = null;

    this.parentService.getParentNotifications().subscribe({
      next: (notifications) => {
        this.notifications = notifications;
        this.filteredNotifications = [...notifications];
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des notifications:', error);
        this.error = 'Impossible de charger vos notifications. Veuillez réessayer.';
        this.isLoading = false;
      }
    });
  }

  refreshNotifications() {
    this.loadNotifications();
  }

  filterNotifications() {
    this.filteredNotifications = this.notifications.filter(notification => {
      const statusMatch = this.statusFilter === 'all' || 
        (this.statusFilter === 'unread' && !notification.isRead) ||
        (this.statusFilter === 'read' && notification.isRead);
      
      const typeMatch = this.typeFilter === 'all' || 
        notification.type.startsWith(this.typeFilter);
      
      return statusMatch && typeMatch;
    });
  }

  markAsRead(notificationId: string) {
    // TODO: Implémenter la marque comme lue via l'API
    const notification = this.notifications.find(n => n.id === notificationId);
    if (notification) {
      notification.isRead = true;
      this.filterNotifications();
    }
  }

  markAllAsRead() {
    // TODO: Implémenter la marque de toutes comme lues via l'API
    this.notifications.forEach(notification => {
      notification.isRead = true;
    });
    this.filterNotifications();
  }

  deleteNotification(notificationId: string) {
    // TODO: Implémenter la suppression via l'API
    this.notifications = this.notifications.filter(n => n.id !== notificationId);
    this.filterNotifications();
  }

  getNotificationIcon(type: string): string {
    switch (type) {
      case 'DOSSIER_SUBMITTED':
      case 'DOSSIER_APPROVED':
      case 'DOSSIER_REJECTED':
        return 'fas fa-folder-open';
      case 'LINK_VERIFIED':
      case 'LINK_REJECTED':
        return 'fas fa-link';
      case 'SYSTEM_ANNOUNCEMENT':
        return 'fas fa-bullhorn';
      default:
        return 'fas fa-bell';
    }
  }

  getTypeLabel(type: string): string {
    switch (type) {
      case 'DOSSIER_SUBMITTED':
        return 'Dossier soumis';
      case 'DOSSIER_APPROVED':
        return 'Dossier approuvé';
      case 'DOSSIER_REJECTED':
        return 'Dossier rejeté';
      case 'LINK_VERIFIED':
        return 'Lien vérifié';
      case 'LINK_REJECTED':
        return 'Lien rejeté';
      case 'SYSTEM_ANNOUNCEMENT':
        return 'Annonce système';
      default:
        return 'Notification';
    }
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    const now = new Date();
    const diffInHours = Math.floor((now.getTime() - date.getTime()) / (1000 * 60 * 60));
    
    if (diffInHours < 1) {
      return 'À l\'instant';
    } else if (diffInHours < 24) {
      return `Il y a ${diffInHours}h`;
    } else if (diffInHours < 48) {
      return 'Hier';
    } else {
      return date.toLocaleDateString('fr-FR', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      });
    }
  }
}
