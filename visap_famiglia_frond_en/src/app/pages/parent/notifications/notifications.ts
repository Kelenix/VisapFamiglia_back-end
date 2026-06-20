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
  templateUrl: './notifications.html',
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
