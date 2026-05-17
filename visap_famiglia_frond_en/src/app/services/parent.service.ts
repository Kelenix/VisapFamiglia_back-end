import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export interface ParentLinkDto {
  id: string;
  parentId: string;
  childId: string;
  status: 'PENDING' | 'VERIFIED' | 'REJECTED';
  verifiedAt?: string;
  child?: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
  };
}

export interface CreateParentLinkRequest {
  childUserId: string;
}

export interface UpdateParentProfileRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  preferredLanguage?: string;
  address?: string;
  profession?: string;
}

export interface ParentDashboard {
  parentInfo: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    phone?: string;
  };
  children: Array<{
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    linkStatus: 'PENDING' | 'VERIFIED' | 'REJECTED';
    dossiers: Array<{
      id: string;
      dossierNumber: string;
      status: string;
      visaCountry: string;
      createdAt: string;
    }>;
  }>;
  notifications: Array<{
    id: string;
    title: string;
    message: string;
    type: string;
    isRead: boolean;
    createdAt: string;
  }>;
  statistics: {
    totalChildren: number;
    verifiedLinks: number;
    pendingLinks: number;
    totalDossiers: number;
    activeDossiers: number;
  };
}

@Injectable({
  providedIn: 'root'
})
export class ParentService {
  private readonly API_URL = `${environment.apiUrl}/parent-links`;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  /**
   * Crée un lien parent-enfant
   */
  createParentLink(request: CreateParentLinkRequest): Observable<ParentLinkDto> {
    return this.http.post<ParentLinkDto>(this.API_URL, request, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Crée un lien parent-enfant en utilisant l'email de l'enfant
   */
  createParentLinkByEmail(childEmail: string): Observable<ParentLinkDto> {
    const url = `${this.API_URL}/by-email`;
    console.log('=== DEBUG: URL complète:', url);
    console.log('=== DEBUG: Email enfant:', childEmail);
    return this.http.post<ParentLinkDto>(url, { childEmail }, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère tous les liens où l'utilisateur est parent (avec informations de l'enfant)
   */
  getMyParentLinks(): Observable<ParentLinkDto[]> {
    return this.http.get<ParentLinkDto[]>(`${this.API_URL}/parent/parent`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère tous les liens où l'utilisateur est enfant
   */
  getMyChildLinks(): Observable<ParentLinkDto[]> {
    return this.http.get<ParentLinkDto[]>(`${this.API_URL}/parent/child`, {
      headers: this.authService.getAuthHeaders()
    });
  }


  /**
   * Supprime le profil parent
   */
  deleteParentProfile(): Observable<any> {
    // Utilise l'endpoint générique de suppression de compte (/api/v1/users/me)
    return this.authService.softDeleteAccount('Suppression demandée par le parent');
  }

  /**
   * Récupère le tableau de bord parent avec toutes les informations
   */
  getParentDashboard(): Observable<ParentDashboard> {
    return this.http.get<ParentDashboard>(`${environment.apiUrl}/parent/dashboard`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère les enfants liés avec leurs dossiers (uniquement VERIFIED)
   */
  getChildrenWithDossiers(): Observable<any[]> {
    return this.http.get<any[]>(`${environment.apiUrl}/parent/children`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère uniquement les enfants (sans dossiers)
   */
  getChildren(): Observable<any[]> {
    return this.http.get<any[]>(`${environment.apiUrl}/parent/children`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère les dossiers d'un enfant spécifique
   */
  getChildDossiers(childId: string): Observable<any[]> {
    return this.http.get<any[]>(`${environment.apiUrl}/parent/children/${childId}/dossiers`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère les notifications du parent
   */
  getParentNotifications(): Observable<any[]> {
    return this.http.get<any[]>(`${environment.apiUrl}/notifications`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère le profil parent
   */
  getParentProfile(): Observable<any> {
    return this.http.get<any>(`${environment.apiUrl}/parent-profile`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Met à jour le profil parent
   */
  updateParentProfile(profile: UpdateParentProfileRequest): Observable<any> {
    return this.http.put<any>(`${environment.apiUrl}/parent-profile`, profile, {
      headers: this.authService.getAuthHeaders()
    });
  }
}
