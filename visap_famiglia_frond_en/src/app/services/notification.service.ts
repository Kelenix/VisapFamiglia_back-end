import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface Notification {
  id: string;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  createdAt: string;
  readAt?: string;
  metadata?: string;
}

export interface PremiumAssignment {
  id: string;
  student: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
  };
  agent: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
  };
  status: string;
  assignmentReason: string;
  adminNotes?: string;
  createdAt: string;
  updatedAt: string;
  endedAt?: string;
}

export interface PremiumStudent {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  premiumActive: boolean;
  createdAt: string;
  updatedAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private baseUrl = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) { }

  /**
   * Récupère toutes les notifications de l'utilisateur connecté
   */
  getUserNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${environment.apiUrl}/notifications`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère les notifications non lues de l'utilisateur connecté
   */
  getUnreadNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${environment.apiUrl}/notifications/unread`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère le nombre de notifications non lues
   */
  getUnreadCount(): Observable<{ unreadCount: number }> {
    return this.http.get<{ unreadCount: number }>(`${environment.apiUrl}/notifications/unread-count`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Marque une notification comme lue
   */
  markAsRead(notificationId: string): Observable<{ message: string; success: boolean }> {
    return this.http.patch<{ message: string; success: boolean }>(
      `${environment.apiUrl}/notifications/${notificationId}/read`,
      {},
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Marque toutes les notifications comme lues
   */
  markAllAsRead(): Observable<{ message: string; updatedCount: number; success: boolean }> {
    return this.http.patch<{ message: string; updatedCount: number; success: boolean }>(
      `${environment.apiUrl}/notifications/mark-all-read`,
      {},
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Récupère les assignations actives d'un agent
   */
  getAgentAssignments(): Observable<PremiumAssignment[]> {
    return this.http.get<PremiumAssignment[]>(`${environment.apiUrl}/notifications/agent/assignments`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère l'assignation active d'un étudiant
   */
  getStudentAssignment(): Observable<{ hasAssignment: boolean; assignment?: PremiumAssignment }> {
    return this.http.get<{ hasAssignment: boolean; assignment?: PremiumAssignment }>(
      `${environment.apiUrl}/notifications/student/assignment`,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  // === MÉTHODES ADMIN ===

  /**
   * Assigne un étudiant premium à un agent
   */
  assignPremiumStudent(assignmentData: {
    studentId: string;
    agentId: string;
    assignmentReason?: string;
    adminNotes?: string;
  }): Observable<{ message: string; assignment: PremiumAssignment; success: boolean }> {
    return this.http.post<{ message: string; assignment: PremiumAssignment; success: boolean }>(
      `${environment.apiUrl}/admin/premium-assignments`,
      assignmentData,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  /**
   * Récupère tous les étudiants premium
   */
  getPremiumStudents(): Observable<PremiumStudent[]> {
    return this.http.get<PremiumStudent[]>(`${environment.apiUrl}/admin/premium-students`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère toutes les assignations premium
   */
  getPremiumAssignments(): Observable<PremiumAssignment[]> {
    return this.http.get<PremiumAssignment[]>(`${environment.apiUrl}/admin/premium-assignments`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Termine une assignation premium
   */
  endPremiumAssignment(assignmentId: string, reason: string): Observable<{ message: string; assignment: PremiumAssignment; success: boolean }> {
    return this.http.patch<{ message: string; assignment: PremiumAssignment; success: boolean }>(
      `${environment.apiUrl}/admin/premium-assignments/${assignmentId}/end`,
      { reason },
      { headers: this.authService.getAuthHeaders() }
    );
  }
}
