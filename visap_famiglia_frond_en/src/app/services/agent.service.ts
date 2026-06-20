import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { catchError } from 'rxjs/operators';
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

  getDashboard(): Observable<AgentDashboard> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<AgentDashboard>(`${this.apiUrl}/dashboard`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getPendingDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/pending`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getInReviewDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/in-review`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getProcessedDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/processed`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getAllDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers/all`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getAssignedDossiers(): Observable<DossierResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DossierResponse[]>(`${this.apiUrl}/dossiers`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  // NOTE: getAvailableDossiers() et assignDossier() ont été retirés —
  // l'auto-assignation par l'agent n'est pas autorisée, seul l'admin assigne.

  getDocumentsPendingVerification(): Observable<DocumentResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DocumentResponse[]>(`${this.apiUrl}/documents/pending`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getDocumentsInReview(): Observable<DocumentResponse[]> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DocumentResponse[]>(`${this.apiUrl}/documents/in-review`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  getDossierDetails(dossierId: string): Observable<DossierResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DossierResponse>(`${this.apiUrl}/dossiers/${dossierId}`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  approveDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/approve`, {}, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  reviewDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/review`, {}, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  rejectDossier(dossierId: string, reason: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<any>(`${this.apiUrl}/dossiers/${dossierId}/reject`, { reason }, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }

  deleteDossier(dossierId: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.delete<any>(`${this.apiUrl}/dossiers/${dossierId}`, { headers }).pipe(
      catchError(error => { throw error; })
    );
  }
}
