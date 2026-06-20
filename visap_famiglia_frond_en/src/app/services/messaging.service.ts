import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

/**
 * Interfaces pour la messagerie
 */
export interface CreateConversationRequest {
  recipientId: string;
  subject?: string;
  initialMessage?: string;
}

export interface CreateMessageRequest {
  conversationId: string;
  content: string;
}

export interface MessageResponse {
  id: string;
  conversationId: string;
  senderId: string;
  senderEmail: string;
  senderName: string;
  content: string;
  isRead: boolean;
  readAt: string | null;
  createdAt: string;
}

export interface ConversationResponse {
  id: string;
  participant1Id: string;
  participant1Email: string;
  participant1Name: string;
  participant2Id: string;
  participant2Email: string;
  participant2Name: string;
  subject: string | null;
  unreadCount: number;
  lastMessageAt: string;
  lastMessagePreview: string | null;
  archived: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ConversationSummary {
  id: string;
  otherParticipantId: string;
  otherParticipantEmail: string;
  otherParticipantName: string;
  subject: string | null;
  unreadCount: number;
  lastMessageAt: string;
  lastMessagePreview: string | null;
  archived: boolean;
  updatedAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class MessagingService {
  private apiUrl = `${environment.apiUrl}/messaging`;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  /**
   * Crée une nouvelle conversation
   */
  createConversation(request: CreateConversationRequest): Observable<ConversationResponse> {
    return this.http.post<ConversationResponse>(
      `${this.apiUrl}/conversations`,
      request,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Récupère toutes les conversations de l'utilisateur connecté
   */
  getUserConversations(): Observable<ConversationSummary[]> {
    return this.http.get<ConversationSummary[]>(
      `${this.apiUrl}/conversations`,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Récupère une conversation spécifique
   */
  getConversation(conversationId: string): Observable<ConversationResponse> {
    return this.http.get<ConversationResponse>(
      `${this.apiUrl}/conversations/${conversationId}`,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Récupère tous les messages d'une conversation
   */
  getConversationMessages(conversationId: string): Observable<MessageResponse[]> {
    return this.http.get<MessageResponse[]>(
      `${this.apiUrl}/conversations/${conversationId}/messages`,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Envoie un message dans une conversation
   */
  sendMessage(conversationId: string, content: string): Observable<MessageResponse> {
    const request: CreateMessageRequest = {
      conversationId,
      content
    };
    return this.http.post<MessageResponse>(
      `${this.apiUrl}/conversations/${conversationId}/messages`,
      request,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Marque une conversation comme lue
   */
  markConversationAsRead(conversationId: string): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(
      `${this.apiUrl}/conversations/${conversationId}/read`,
      {},
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Archive une conversation
   */
  archiveConversation(conversationId: string): Observable<{ message: string }> {
    return this.http.put<{ message: string }>(
      `${this.apiUrl}/conversations/${conversationId}/archive`,
      {},
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Récupère le nombre de conversations non lues
   */
  getUnreadCount(): Observable<{ unreadCount: number }> {
    return this.http.get<{ unreadCount: number }>(
      `${this.apiUrl}/conversations/unread/count`,
      { headers: this.authService.getAuthHeaders() }
    );
  }
}

