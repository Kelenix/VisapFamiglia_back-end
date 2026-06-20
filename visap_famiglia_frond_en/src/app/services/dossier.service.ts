import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap, catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export interface DossierHistoryEntry {
  id:            string;
  oldStatus:     string | null;
  newStatus:     string;
  changedByName: string | null;
  changedAt:     string;
  comment:       string | null;
}

export interface DossierResponse {
  id: string;
  dossierNumber: string;
  visaCountry: string;
  status: string;
  dossierStatus: string; // alias pour compatibilité avec agent.service.ts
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
}

export interface CreateDossierRequest {
  visaCountry: string;
}

@Injectable({
  providedIn: 'root'
})
export class DossierService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient, private authService: AuthService) { }

  /**
   * Crée un nouveau dossier de visa
   */
  createDossier(request: CreateDossierRequest): Observable<DossierResponse> {
    const url = `${this.apiUrl}/dossiers`;
    const headers = this.authService.getAuthHeaders();
    
    console.log('Création d\'un nouveau dossier:', request);
    console.log('URL complète:', url);
    console.log('API URL configurée:', this.apiUrl);
    console.log('Headers d\'authentification:', headers);
    
    return this.http.post<DossierResponse>(url, request, { headers }).pipe(
      tap(response => {
        console.log('Réponse du serveur pour la création du dossier:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la création du dossier:', error);
        console.error('Status:', error.status);
        console.error('Message:', error.message);
        console.error('URL tentée:', url);
        console.error('Headers utilisés:', headers);
        throw error;
      })
    );
  }

  /**
   * Récupère tous les dossiers de visa
   */
  getAllDossiers(): Observable<DossierResponse[]> {
    const url = `${this.apiUrl}/dossiers`;
    const headers = this.authService.getAuthHeaders();
    console.log('Récupération de tous les dossiers');
    console.log('URL:', url);
    console.log('Headers d\'authentification:', headers);
    return this.http.get<DossierResponse[]>(url, { headers });
  }

  /**
   * Récupère un dossier par son ID
   */
  getDossierById(id: string): Observable<DossierResponse> {
    const url = `${this.apiUrl}/dossiers/${id}`;
    const headers = this.authService.getAuthHeaders();
    console.log('Récupération du dossier:', id);
    return this.http.get<DossierResponse>(url, { headers });
  }

  /**
   * Met à jour un dossier
   */
  updateDossier(id: string, visaCountry: string): Observable<DossierResponse> {
    const url = `${this.apiUrl}/dossiers/${id}`;
    const headers = this.authService.getAuthHeaders();
    const body = { visaCountry };
    console.log('Mise à jour du dossier:', id, body);
    return this.http.patch<DossierResponse>(url, body, { headers });
  }

  /**
   * Soumet un dossier pour traitement
   */
  submitDossier(id: string): Observable<any> {
    const url = `${this.apiUrl}/dossiers/${id}/submit`;
    const headers = this.authService.getAuthHeaders();
    console.log('Soumission du dossier:', id);
    return this.http.post(url, {}, { headers });
  }

  /**
   * Supprime un dossier
   */
  deleteDossier(id: string): Observable<any> {
    const url = `${this.apiUrl}/dossiers/${id}`;
    const headers = this.authService.getAuthHeaders();
    console.log('Suppression du dossier:', id);
    console.log('URL complète:', url);
    console.log('Headers d\'authentification:', headers);
    
    return this.http.delete<any>(url, { headers }).pipe(
      tap(response => {
        console.log('Réponse du serveur pour la suppression du dossier:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la suppression du dossier:', error);
        console.error('Status:', error.status);
        console.error('Message:', error.message);
        console.error('URL tentée:', url);
        console.error('Headers utilisés:', headers);
        throw error;
      })
    );
  }

  /**
   * Récupère les informations de progression d'un dossier
   */
  getDossierProgress(id: string): Observable<any> {
    const url = `${this.apiUrl}/dossiers/${id}/progress`;
    const headers = this.authService.getAuthHeaders();
    
    return this.http.get<any>(url, { headers }).pipe(
      tap(response => {
        console.log('Progression du dossier récupérée:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération de la progression:', error);
        throw error;
      })
    );
  }


  /**
   * Récupère les documents manquants d'un dossier
   */
  getMissingDocuments(dossierId: string): Observable<string[]> {
    const url = `${this.apiUrl}/dossiers/${dossierId}/missing-documents`;
    const headers = this.authService.getAuthHeaders();
    
    console.log('Récupération des documents manquants du dossier:', dossierId);
    console.log('URL complète:', url);
    
    return this.http.get<string[]>(url, { headers }).pipe(
      tap(response => {
        console.log('Documents manquants récupérés:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de la récupération des documents manquants:', error);
        throw error;
      })
    );
  }

  /**
   * Renouvelle un dossier rejeté (le remet en statut DRAFT)
   */
  renewDossier(dossierId: string): Observable<any> {
    const url = `${this.apiUrl}/dossiers/${dossierId}/renew`;
    const headers = this.authService.getAuthHeaders();
    
    console.log('Renouvellement du dossier:', dossierId);
    
    return this.http.post<any>(url, {}, { headers }).pipe(
      tap(response => {
        console.log('Dossier renouvelé avec succès:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors du renouvellement du dossier:', error);
        throw error;
      })
    );
  }

  /**
   * Contacte un agent Visa pour un dossier
   */
  getDossierHistory(dossierId: string): Observable<DossierHistoryEntry[]> {
    return this.http.get<DossierHistoryEntry[]>(
      `${this.apiUrl}/dossiers/${dossierId}/history`,
      { headers: this.authService.getAuthHeaders() }
    );
  }

  contactAgent(dossierId: string, contactData: any): Observable<any> {
    const url = `${this.apiUrl}/dossiers/${dossierId}/contact-agent`;
    const headers = this.authService.getAuthHeaders();
    
    console.log('Contact agent pour le dossier:', dossierId);
    console.log('Données de contact:', contactData);
    console.log('URL complète:', url);
    
    return this.http.post<any>(url, contactData, { headers }).pipe(
      tap(response => {
        console.log('Demande de contact envoyée:', response);
      }),
      catchError(error => {
        console.error('Erreur HTTP lors de l\'envoi de la demande de contact:', error);
        throw error;
      })
    );
  }
}
