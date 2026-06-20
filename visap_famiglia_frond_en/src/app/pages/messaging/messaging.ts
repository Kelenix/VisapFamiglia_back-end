import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MessagingService, ConversationSummary } from '../../services/messaging.service';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-messaging',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './messaging.html',
  styleUrl: './messaging.css'
})
export class MessagingComponent implements OnInit, OnDestroy {
  conversations: ConversationSummary[] = [];
  loading = false;
  error: string | null = null;
  unreadCount = 0;
  searchTerm = '';
  currentUserRole: string | null = null;
  dashboardRoute: string = '';

  constructor(
    private messagingService: MessagingService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    document.body.classList.add('messaging-page');
    document.documentElement.classList.add('messaging-page');
    this.loadConversations();
    this.loadUnreadCount();
    this.determineDashboardRoute();
  }

  ngOnDestroy(): void {
    document.body.classList.remove('messaging-page');
    document.documentElement.classList.remove('messaging-page');
  }

  determineDashboardRoute(): void {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        if (user?.roles && user.roles.length > 0) {
          this.currentUserRole = user.roles[0];
          if (this.currentUserRole === 'ROLE_ETUDIANT') {
            this.dashboardRoute = '/student/dashboard';
          } else if (this.currentUserRole === 'ROLE_AGENT') {
            this.dashboardRoute = '/agent';
          } else if (this.currentUserRole === 'ROLE_ADMIN') {
            this.dashboardRoute = '/admin';
          } else if (this.currentUserRole === 'ROLE_PARENT') {
            this.dashboardRoute = '/parent/dashboard';
          } else if (this.currentUserRole === 'ROLE_GARANT') {
            this.dashboardRoute = '/guarantor/dashboard';
          }
        }
      },
      error: (err) => {
        console.error('Erreur lors du chargement de l\'utilisateur', err);
      }
    });
  }

  goToDashboard(): void {
    if (this.dashboardRoute) {
      this.router.navigate([this.dashboardRoute]);
    } else {
      // Fallback vers la page d'accueil si aucun dashboard n'est trouvé
      this.router.navigate(['/']);
    }
  }

  loadConversations(): void {
    this.loading = true;
    this.error = null;
    this.messagingService.getUserConversations().subscribe({
      next: (conversations) => {
        this.conversations = conversations || [];
        this.loading = false;
        // Ne pas afficher d'erreur si la liste est simplement vide
        if (this.conversations.length === 0) {
          this.error = null;
        }
      },
      error: (err) => {
        console.error('Erreur lors du chargement des conversations:', err);
        // En cas d'erreur, afficher une liste vide plutôt qu'une erreur
        this.conversations = [];
        this.loading = false;
        // Ne pas afficher d'erreur si c'est juste une liste vide (404 ou liste vide)
        if (err.status && err.status !== 404 && err.status !== 200) {
          this.error = 'Erreur lors du chargement des conversations';
        } else {
          this.error = null; // Pas d'erreur affichée si c'est juste une liste vide
        }
      }
    });
  }

  loadUnreadCount(): void {
    this.messagingService.getUnreadCount().subscribe({
      next: (response) => {
        this.unreadCount = response?.unreadCount || 0;
      },
      error: (err) => {
        console.error('Erreur lors du chargement du nombre de messages non lus', err);
        // En cas d'erreur, mettre le compteur à 0
        this.unreadCount = 0;
      }
    });
  }

  get filteredConversations(): ConversationSummary[] {
    if (!this.conversations || this.conversations.length === 0) {
      return [];
    }
    if (!this.searchTerm.trim()) {
      return this.conversations;
    }
    const term = this.searchTerm.toLowerCase();
    return this.conversations.filter(conv =>
      conv && (
        (conv.otherParticipantName && conv.otherParticipantName.toLowerCase().includes(term)) ||
        (conv.otherParticipantEmail && conv.otherParticipantEmail.toLowerCase().includes(term)) ||
        (conv.subject && conv.subject.toLowerCase().includes(term)) ||
        (conv.lastMessagePreview && conv.lastMessagePreview.toLowerCase().includes(term))
      )
    );
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'Date inconnue';
    try {
      const date = new Date(dateString);
      if (isNaN(date.getTime())) return 'Date inconnue';
      
      const now = new Date();
      const diffMs = now.getTime() - date.getTime();
      const diffMins = Math.floor(diffMs / 60000);
      const diffHours = Math.floor(diffMs / 3600000);
      const diffDays = Math.floor(diffMs / 86400000);

      if (diffMins < 1) return 'À l\'instant';
      if (diffMins < 60) return `Il y a ${diffMins} min`;
      if (diffHours < 24) return `Il y a ${diffHours}h`;
      if (diffDays < 7) return `Il y a ${diffDays}j`;
      return date.toLocaleDateString('fr-FR');
    } catch (e) {
      return 'Date inconnue';
    }
  }

  openConversation(conversationId: string): void {
    this.router.navigate(['/messaging', conversationId]);
  }

  archiveConversation(event: Event, conversationId: string): void {
    event.stopPropagation();
    this.messagingService.archiveConversation(conversationId).subscribe({
      next: () => {
        this.loadConversations();
        this.loadUnreadCount();
      },
      error: (err) => {
        console.error('Erreur lors de l\'archivage', err);
      }
    });
  }
}

