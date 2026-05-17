import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap, catchError } from 'rxjs/operators';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface AgentDashboard {
  statistics: {
    totalDossiers: number;
    pendingDossiers: number;
    inReviewDossiers: number;
    approvedDossiers: number;
    rejectedDossiers: number;
  };
  pendingDossiers: DossierResponse[];
  inReviewDossiers: DossierResponse[];
}

export interface DossierResponse {
  id: string;
  dossierNumber: string;
  visaCountry: string;
  dossierStatus: string;
  status: string; // alias pour compatibilité avec dossier.service.ts
  createdAt: string;
  submittedAt?: string;
  rejectionReason?: string;
  assignedAgent?: {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
  } | null;
  owner: {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
  };
  isComplete?: boolean;
  missingDocumentsCount?: number;
  missingDocuments?: string[];
}

export interface DocumentResponse {
  id: string;
  type: string;
  contentType: string;
  sizeBytes: number;
  originalFilename: string;
  verificationStatus: string;
  createdAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class AgentService {
  private apiUrl = `${environment.apiUrl}/agent`;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  /**
   * Récupère le dashboard agent avec les statistiques
   */
  getDashboard(): Observable<AgentDashboard> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<AgentDashboard>(`${this.apiUrl}/dashboard`, { headers }).pipe(
      tap(response => {
        console.log('Dashboard agent récupéré:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération du dashboard agent:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère les dossiers en attente de traitement
   */
  getPendingDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/pending`, { headers }).pipe(
      tap(response => {
        console.log('Dossiers en attente récupérés:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des dossiers en attente:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère les dossiers en cours de révision
   */
  getInReviewDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/in-review`, { headers }).pipe(
      tap(response => {
        console.log('Dossiers en révision récupérés:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des dossiers en révision:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère tous les dossiers traités (approuvés et rejetés)
   */
  getProcessedDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/processed`, { headers }).pipe(
      tap(dossiers => {
        console.log('Dossiers traités récupérés:', dossiers);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des dossiers traités:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère tous les dossiers (tous statuts, assignés ou non)
   * Permet à l'agent de voir tous les dossiers comme l'administrateur
   */
  getAllDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/all`, { headers }).pipe(
      tap(dossiers => {
        console.log('Tous les dossiers récupérés:', dossiers);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération de tous les dossiers:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère tous les dossiers assignés à l'agent connecté
   */
  getAssignedDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers`, { headers }).pipe(
      tap(dossiers => {
        console.log('Dossiers assignés récupérés:', dossiers);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des dossiers assignés:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère les dossiers disponibles (non assignés) que l'agent peut s'assigner
   */
  getAvailableDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/available`, { headers }).pipe(
      tap(dossiers => {
        console.log('Dossiers disponibles récupérés:', dossiers);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des dossiers disponibles:', error);
        throw error;
      })
    );
  }

  /**
   * Assigne un dossier à l'agent connecté
   */
  assignDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    console.log('=== DEBUG: Appel API assignDossier pour dossier:', dossierId);
    console.log('=== DEBUG: URL:', `${this.apiUrl}/dossiers/${dossierId}/assign`);
    console.log('=== DEBUG: Headers:', headers);
    
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/assign`, {}, { headers }).pipe(
      tap(response => {
        console.log('Dossier assigné:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de l\'assignation du dossier:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère les documents en attente de vérification
   */
  getDocumentsPendingVerification(): Observable<DocumentResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DocumentResponse[]>(`${this.apiUrl}/documents/pending`, { headers }).pipe(
      tap(response => {
        console.log('Documents en attente récupérés:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des documents en attente:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère les documents en cours de révision
   */
  getDocumentsInReview(): Observable<DocumentResponse[]> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DocumentResponse[]>(`${this.apiUrl}/documents/in-review`, { headers }).pipe(
      tap(response => {
        console.log('Documents en révision récupérés:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des documents en révision:', error);
        throw error;
      })
    );
  }

  /**
   * Récupère les détails d'un dossier spécifique
   */
  getDossierDetails(dossierId: string): Observable<DossierResponse> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<DossierResponse>(`${this.apiUrl}/dossiers/${dossierId}`, { headers }).pipe(
      tap(response => {
        console.log('Détails du dossier récupérés:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des détails du dossier:', error);
        throw error;
      })
    );
  }

  /**
   * Approuve un dossier
   */
  approveDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/approve`, {}, { headers }).pipe(
      tap(response => {
        console.log('Dossier approuvé:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de l\'approbation du dossier:', error);
        throw error;
      })
    );
  }

  /**
   * Met un dossier en révision
   */
  reviewDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/review`, {}, { headers }).pipe(
      tap(response => {
        console.log('Dossier mis en révision:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la mise en révision du dossier:', error);
        throw error;
      })
    );
  }

  /**
   * Rejette un dossier
   */
  rejectDossier(dossierId: string, reason: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/reject`, { reason }, { headers }).pipe(
      tap(response => {
        console.log('Dossier rejeté:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors du rejet du dossier:', error);
        throw error;
      })
    );
  }

  /**
   * Supprime un dossier
   */
  deleteDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    
    return this.http.delete<any>(`${this.apiUrl}/dossiers/${dossierId}`, { headers }).pipe(
      tap(response => {
        console.log('Dossier supprimé:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la suppression du dossier:', error);
        throw error;
      })
    );
  }
}
