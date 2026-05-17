import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MessagingService, MessageResponse, ConversationResponse } from '../../services/messaging.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-conversation-detail',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './conversation-detail.html',
  styleUrl: './conversation-detail.css'
})
export class ConversationDetailComponent implements OnInit, OnDestroy {
  conversationId: string | null = null;
  conversation: ConversationResponse | null = null;
  messages: MessageResponse[] = [];
  newMessage = '';
  loading = false;
  sending = false;
  error: string | null = null;
  currentUserId: string | null = null;
  dashboardRoute: string = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private messagingService: MessagingService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    document.body.classList.add('messaging-page');
    document.documentElement.classList.add('messaging-page');
    this.route.params.subscribe(params => {
      this.conversationId = params['id'];
      this.loadConversation();
      this.loadMessages();
      this.markAsRead();
    });
    
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        this.currentUserId = user?.id || null;
      },
      error: (err) => {
        console.error('Erreur lors du chargement de l\'utilisateur', err);
      }
    });

    this.determineDashboardRoute();
  }

  ngOnDestroy(): void {
    document.body.classList.remove('messaging-page');
    document.documentElement.classList.remove('messaging-page');
  }

  loadConversation(): void {
    if (!this.conversationId) return;
    
    this.loading = true;
    this.messagingService.getConversation(this.conversationId).subscribe({
      next: (conversation) => {
        this.conversation = conversation;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement de la conversation';
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadMessages(): void {
    if (!this.conversationId) return;
    
    this.messagingService.getConversationMessages(this.conversationId).subscribe({
      next: (messages) => {
        this.messages = messages;
        setTimeout(() => this.scrollToBottom(), 100);
      },
      error: (err) => {
        console.error('Erreur lors du chargement des messages', err);
      }
    });
  }

  markAsRead(): void {
    if (!this.conversationId) return;
    
    this.messagingService.markConversationAsRead(this.conversationId).subscribe({
      next: () => {
        // Recharger pour mettre à jour le compteur
        this.loadConversation();
      },
      error: (err) => {
        console.error('Erreur lors du marquage comme lu', err);
      }
    });
  }

  sendMessage(): void {
    if (!this.newMessage.trim() || !this.conversationId || this.sending) return;
    
    this.sending = true;
    this.messagingService.sendMessage(this.conversationId, this.newMessage.trim()).subscribe({
      next: (message) => {
        this.messages.push(message);
        this.newMessage = '';
        this.sending = false;
        this.loadConversation(); // Mettre à jour la conversation
        setTimeout(() => this.scrollToBottom(), 100);
      },
      error: (err) => {
        this.error = 'Erreur lors de l\'envoi du message';
        this.sending = false;
        console.error(err);
      }
    });
  }

  getOtherParticipant(): string {
    if (!this.conversation || !this.currentUserId) return '';
    if (this.conversation.participant1Id === this.currentUserId) {
      return this.conversation.participant2Name;
    }
    return this.conversation.participant1Name;
  }

  getOtherParticipantEmail(): string {
    if (!this.conversation || !this.currentUserId) return '';
    if (this.conversation.participant1Id === this.currentUserId) {
      return this.conversation.participant2Email;
    }
    return this.conversation.participant1Email;
  }

  isMyMessage(message: MessageResponse): boolean {
    return message.senderId === this.currentUserId;
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'À l\'instant';
    if (diffMins < 60) return `Il y a ${diffMins} min`;
    if (diffHours < 24) return `Il y a ${diffHours}h`;
    if (diffDays < 7) return `Il y a ${diffDays}j`;
    return date.toLocaleDateString('fr-FR', { 
      day: 'numeric', 
      month: 'short', 
      hour: '2-digit', 
      minute: '2-digit' 
    });
  }

  scrollToBottom(): void {
    const messagesContainer = document.querySelector('.messages-container');
    if (messagesContainer) {
      messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }
  }

  goBack(): void {
    this.router.navigate(['/messaging']);
  }

  determineDashboardRoute(): void {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        if (user?.roles && user.roles.length > 0) {
          const role = user.roles[0];
          if (role === 'ROLE_ETUDIANT') {
            this.dashboardRoute = '/student/dashboard';
          } else if (role === 'ROLE_AGENT') {
            this.dashboardRoute = '/agent';
          } else if (role === 'ROLE_ADMIN') {
            this.dashboardRoute = '/admin';
          } else if (role === 'ROLE_PARENT') {
            this.dashboardRoute = '/parent/dashboard';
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
      this.router.navigate(['/messaging']);
    }
  }
}

