import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export interface GlobalStatistics {
  dossiers: {
    total: number;
    submitted: number;
    inReview: number;
    approved: number;
    rejected: number;
    draft: number;
  };
  users: {
    total: number;
    students: number;
    parents: number;
    guarantors: number;
    agents: number;
    admins: number;
  };
  performance: {
    approvalRate: number;
    rejectionRate: number;
    pendingRate: number;
  };
}

export interface DossierStatistics {
  submitted: number;
  inReview: number;
  approved: number;
  rejected: number;
  draft: number;
}

export interface UserStatistics {
  total: number;
  students: number;
  parents: number;
  guarantors: number;
  agents: number;
  admins: number;
}

@Injectable({
  providedIn: 'root'
})
export class GlobalStatisticsService {
  private apiUrl = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient, private authService: AuthService) {}

  /**
   * Récupère les statistiques globales du système
   */
  getGlobalStatistics(): Observable<GlobalStatistics> {
    return this.http.get<GlobalStatistics>(`${this.apiUrl}/statistics`, { headers: this.authService.getAuthHeaders() });
  }

  /**
   * Récupère les statistiques détaillées des dossiers
   */
  getDossierStatistics(): Observable<DossierStatistics> {
    return this.http.get<DossierStatistics>(`${this.apiUrl}/statistics/dossiers`, { headers: this.authService.getAuthHeaders() });
  }

  /**
   * Récupère les statistiques des utilisateurs
   */
  getUserStatistics(): Observable<UserStatistics> {
    return this.http.get<UserStatistics>(`${this.apiUrl}/statistics/users`, { headers: this.authService.getAuthHeaders() });
  }
}
