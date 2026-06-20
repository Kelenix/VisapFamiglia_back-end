import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { NotificationService, Notification, PremiumAssignment } from '../../../services/notification.service';
import { MessageService } from '../../../services/message.service';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './notifications.html',
  styleUrls: ['./notifications.css']
})
export class NotificationsComponent implements OnInit, OnDestroy {

  // Données
  notifications: Notification[] = [];
  unreadCount = 0;
  assignment: PremiumAssignment | null = null;

  // États de chargement
  loading = false;
  markingAsRead = false;

  // Messages
  success = '';
  error = '';
  private successTimeout: any = null;
  private errorTimeout: any = null;

  constructor(
    private notificationService: NotificationService,
    private messageService: MessageService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.loadNotifications();
    this.loadAssignment();
    this.loadUnreadCount();
  }

  /**
   * Affiche un message de succès avec auto-dismiss
   */
  private showSuccess(message: string, duration: number = 3000): void {
    this.clearMessages();
    this.success = message;
    this.successTimeout = setTimeout(() => {
      this.success = '';
    }, duration);
  }

  /**
   * Affiche un message d'erreur avec auto-dismiss
   */
  private showError(message: string, duration: number = 5000): void {
    this.clearMessages();
    this.error = message;
    this.errorTimeout = setTimeout(() => {
      this.error = '';
    }, duration);
  }

  /**
   * Ferme le message de succès
   */
  closeSuccess(): void {
    this.success = '';
    if (this.successTimeout) {
      clearTimeout(this.successTimeout);
      this.successTimeout = null;
    }
  }

  /**
   * Ferme le message d'erreur
   */
  closeError(): void {
    this.error = '';
    if (this.errorTimeout) {
      clearTimeout(this.errorTimeout);
      this.errorTimeout = null;
    }
  }

  /**
   * Efface tous les messages
   */
  private clearMessages(): void {
    if (this.successTimeout) {
      clearTimeout(this.successTimeout);
      this.successTimeout = null;
    }
    if (this.errorTimeout) {
      clearTimeout(this.errorTimeout);
      this.errorTimeout = null;
    }
    this.success = '';
    this.error = '';
  }

  /**
   * Obtient l'icône selon le type de notification
   */
  getNotificationIcon(type: string): string {
    switch (type) {
      case 'DOSSIER_SUBMITTED':
        return 'fas fa-paper-plane';
      case 'DOSSIER_ASSIGNED':
        return 'fas fa-user-tie';
      case 'DOSSIER_IN_REVIEW':
        return 'fas fa-search';
      case 'DOSSIER_APPROVED':
        return 'fas fa-check-circle';
      case 'DOSSIER_REJECTED':
        return 'fas fa-times-circle';
      case 'CERTIFICATE_VALIDATED':
        return 'fas fa-certificate';
      case 'CERTIFICATE_REJECTED':
        return 'fas fa-exclamation-triangle';
      case 'ONBOARDING_STEP_COMPLETED':
        return 'fas fa-step-forward';
      case 'ONBOARDING_COMPLETED':
        return 'fas fa-trophy';
      case 'PREMIUM_ASSIGNMENT':
        return 'fas fa-crown';
      case 'AGENT_CONTACT':
        return 'fas fa-comments';
      case 'SYSTEM_ANNOUNCEMENT':
        return 'fas fa-bullhorn';
      case 'REMINDER':
        return 'fas fa-clock';
      case 'WELCOME':
        return 'fas fa-hand-wave';
      default:
        return 'fas fa-bell';
    }
  }

  /**
   * Obtient la couleur selon le type de notification
   */
  getNotificationColor(type: string): string {
    switch (type) {
      case 'DOSSIER_APPROVED':
      case 'CERTIFICATE_VALIDATED':
      case 'ONBOARDING_COMPLETED':
        return 'success';
      case 'DOSSIER_REJECTED':
      case 'CERTIFICATE_REJECTED':
        return 'danger';
      case 'DOSSIER_IN_REVIEW':
      case 'DOSSIER_ASSIGNED':
        return 'warning';
      case 'PREMIUM_ASSIGNMENT':
        return 'premium';
      case 'SYSTEM_ANNOUNCEMENT':
        return 'info';
      default:
        return 'primary';
    }
  }

  /**
   * Obtient le texte de statut selon le type de notification
   */
  getNotificationStatusText(type: string): string {
    switch (type) {
      case 'DOSSIER_SUBMITTED':
        return 'Soumis';
      case 'DOSSIER_ASSIGNED':
        return 'Assigné';
      case 'DOSSIER_IN_REVIEW':
        return 'En révision';
      case 'DOSSIER_APPROVED':
        return 'Approuvé';
      case 'DOSSIER_REJECTED':
        return 'Rejeté';
      case 'CERTIFICATE_VALIDATED':
        return 'Validé';
      case 'CERTIFICATE_REJECTED':
        return 'Rejeté';
      case 'ONBOARDING_STEP_COMPLETED':
        return 'Étape complétée';
      case 'ONBOARDING_COMPLETED':
        return 'Terminé';
      case 'PREMIUM_ASSIGNMENT':
        return 'Assignation premium';
      case 'AGENT_CONTACT':
        return 'Contact agent';
      case 'SYSTEM_ANNOUNCEMENT':
        return 'Annonce système';
      case 'REMINDER':
        return 'Rappel';
      case 'WELCOME':
        return 'Bienvenue';
      default:
        return 'Notification';
    }
  }

  /**
   * Charge les notifications de l'étudiant
   */
  loadNotifications(): void {
    this.loading = true;
    this.error = ''; // Effacer les erreurs précédentes
    this.notificationService.getUserNotifications().subscribe({
      next: (notifications) => {
        this.notifications = notifications || [];
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des notifications:', error);
        // Ne pas afficher d'erreur si c'est juste une liste vide (404 ou liste vide)
        if (error.status && error.status !== 404 && error.status !== 200) {
          this.showError('Erreur lors du chargement des notifications. Veuillez réessayer.', 5000);
        } else {
          // Liste vide normale, pas d'erreur à afficher
          this.notifications = [];
        }
        this.loading = false;
      }
    });
  }

  /**
   * Charge l'assignation premium de l'étudiant
   */
  loadAssignment(): void {
    this.notificationService.getStudentAssignment().subscribe({
      next: (response) => {
        this.assignment = response.assignment || null;
        console.log('=== DEBUG: Assignation chargée:', this.assignment);
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du chargement de l\'assignation:', error);
      }
    });
  }

  /**
   * Charge le nombre de notifications non lues
   */
  loadUnreadCount(): void {
    this.notificationService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadCount = response?.unreadCount || 0;
        console.log('=== DEBUG: Nombre de notifications non lues:', this.unreadCount);
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du chargement du compteur:', error);
        // En cas d'erreur, mettre le compteur à 0 pour éviter les problèmes d'affichage
        this.unreadCount = 0;
      }
    });
  }

  /**
   * Marque une notification comme lue
   */
  markAsRead(notification: Notification): void {
    if (notification.isRead) return;

    this.markingAsRead = true;
    this.notificationService.markAsRead(notification.id).subscribe({
      next: (response) => {
        console.log('=== DEBUG: Notification marquée comme lue:', response);
        notification.isRead = true;
        notification.readAt = new Date().toISOString();
        this.unreadCount = Math.max(0, this.unreadCount - 1);
        this.markingAsRead = false;
        // Ne pas afficher de message de succès pour chaque notification marquée
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du marquage:', error);
        this.showError('Erreur lors du marquage de la notification', 3000);
        this.markingAsRead = false;
      }
    });
  }

  /**
   * Marque toutes les notifications comme lues
   */
  markAllAsRead(): void {
    this.markingAsRead = true;
    this.notificationService.markAllAsRead().subscribe({
      next: (response) => {
        console.log('=== DEBUG: Toutes les notifications marquées comme lues:', response);
        this.notifications.forEach(notification => {
          notification.isRead = true;
          notification.readAt = new Date().toISOString();
        });
        this.unreadCount = 0;
        this.showSuccess('Toutes les notifications ont été marquées comme lues', 3000);
        this.markingAsRead = false;
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du marquage de toutes les notifications:', error);
        this.showError('Erreur lors du marquage de toutes les notifications', 5000);
        this.markingAsRead = false;
      }
    });
  }

  /**
   * Obtient le nom complet d'un utilisateur
   */
  getFullName(firstName: string, lastName: string): string {
    return `${firstName} ${lastName}`;
  }

  /**
   * Obtient le type de notification formaté
   */
  getNotificationType(type: string): string {
    const typeMap: { [key: string]: string } = {
      'PREMIUM_ASSIGNMENT': 'Assignation Premium',
      'AGENT_CONTACT': 'Contact Agent',
      'DOSSIER_UPDATE': 'Mise à jour Dossier',
      'SYSTEM_ANNOUNCEMENT': 'Annonce Système',
      'REMINDER': 'Rappel'
    };
    return typeMap[type] || type;
  }

  /**
   * Obtient la classe CSS pour le type de notification
   */
  getTypeClass(type: string): string {
    const classMap: { [key: string]: string } = {
      'PREMIUM_ASSIGNMENT': 'type-premium',
      'AGENT_CONTACT': 'type-contact',
      'DOSSIER_UPDATE': 'type-update',
      'SYSTEM_ANNOUNCEMENT': 'type-announcement',
      'REMINDER': 'type-reminder'
    };
    return classMap[type] || 'type-default';
  }

  /**
   * Formate une date
   */
  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  /**
   * Obtient le temps relatif (ex: "il y a 2 heures")
   */
  getRelativeTime(dateString: string): string {
    const now = new Date();
    const date = new Date(dateString);
    const diffInMinutes = Math.floor((now.getTime() - date.getTime()) / (1000 * 60));

    if (diffInMinutes < 1) return 'À l\'instant';
    if (diffInMinutes < 60) return `Il y a ${diffInMinutes} minute${diffInMinutes > 1 ? 's' : ''}`;
    
    const diffInHours = Math.floor(diffInMinutes / 60);
    if (diffInHours < 24) return `Il y a ${diffInHours} heure${diffInHours > 1 ? 's' : ''}`;
    
    const diffInDays = Math.floor(diffInHours / 24);
    if (diffInDays < 7) return `Il y a ${diffInDays} jour${diffInDays > 1 ? 's' : ''}`;
    
    return this.formatDate(dateString);
  }

  /**
   * Rafraîchit les données
   */
  refresh(): void {
    this.loadNotifications();
    this.loadAssignment();
    this.loadUnreadCount();
  }

  /**
   * Contacte l'agent assigné
   */
  contactAgent(): void {
    if (this.assignment) {
      // Ici, on pourrait ouvrir un modal de contact ou rediriger vers une page de contact
      console.log('=== DEBUG: Contact de l\'agent:', this.assignment.agent);
      this.success = `Contact avec l'agent ${this.getFullName(this.assignment.agent.firstName, this.assignment.agent.lastName)} initié`;
    }
  }

  /**
   * Retourne à la page précédente
   */
  goBack(): void {
    this.router.navigate(['/student/dashboard']);
  }

  ngOnDestroy(): void {
    this.clearMessages();
  }
}
