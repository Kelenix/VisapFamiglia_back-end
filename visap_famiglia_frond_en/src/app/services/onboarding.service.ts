import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpRequest, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface OnboardingStatus {
  currentStep: string;
  stepDescription: string;
  b2CertificateProvided: boolean;
  b2CertificateValidated: boolean;
  canAccessDashboard: boolean;
  isBlocked: boolean;
  message: string;
  submittedAt: string | null;
  validatedAt: string | null;
  b2CertificateType?: string;
  b2CertificateScore?: string;
  b2CertificateFilename?: string;
  rejectionNotes?: string;
}

export interface B2CertificateRequest {
  filename: string;
  certificateType: string;
}

export interface DashboardAccess {
  canAccessDashboard: boolean;
  isBlocked: boolean;
  message: string;
}

export interface OnboardingStats {
  totalStudents: number;
  completedOnboarding: number;
  pendingB2Validation: number;
  blockedStudents: number;
}

@Injectable({
  providedIn: 'root'
})
export class OnboardingService {
  private readonly API_URL = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  getOnboardingStatus(): Observable<OnboardingStatus> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<OnboardingStatus>(`${this.API_URL}/student/onboarding/status`, { headers });
  }

  initializeOnboarding(): Observable<OnboardingStatus> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<OnboardingStatus>(`${this.API_URL}/student/onboarding/initialize`, {}, { headers });
  }


  submitB2Certificate(certificateData: B2CertificateRequest, file?: File): Observable<OnboardingStatus> {
    // Si un fichier est fourni, utiliser FormData pour l'upload multipart
    if (file) {
      const formData = new FormData();
      formData.append('certificateType', certificateData.certificateType);
      formData.append('file', file);
      
      // Le cookie httpOnly est envoyé automatiquement via withCredentials (intercepteur).
      // Ne pas définir Content-Type — le navigateur le gère avec le boundary FormData.
      return this.http.post<OnboardingStatus>(`${this.API_URL}/student/onboarding/submit-b2-certificate`, formData);
    } else {
      // Fallback pour compatibilité (sans fichier)
      const headers = this.authService.getAuthHeaders();
      return this.http.post<OnboardingStatus>(`${this.API_URL}/student/onboarding/submit-b2-certificate`, certificateData, { headers });
    }
  }

  /**
   * Soumet le diplôme B2 avec suivi de progression HTTP réel.
   * Émet des événements HttpEvent<OnboardingStatus> incluant UploadProgress.
   */
  submitB2CertificateWithProgress(certificateData: B2CertificateRequest, file: File): Observable<HttpEvent<OnboardingStatus>> {
    const formData = new FormData();
    formData.append('certificateType', certificateData.certificateType);
    formData.append('file', file);

    const req = new HttpRequest(
      'POST',
      `${this.API_URL}/student/onboarding/submit-b2-certificate`,
      formData,
      { reportProgress: true }
    );

    return this.http.request<OnboardingStatus>(req);
  }

  checkDashboardAccess(): Observable<DashboardAccess> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DashboardAccess>(`${this.API_URL}/student/onboarding/dashboard-access`, { headers });
  }

  getOnboardingStats(): Observable<OnboardingStats> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<OnboardingStats>(`${this.API_URL}/student/onboarding/stats`, { headers });
  }

  validateB2Certificate(userId: string, notes: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post(`${this.API_URL}/student/onboarding/validate-b2-certificate/${userId}`, 
      { notes }, { headers });
  }

  // Méthodes utilitaires pour vérifier l'état d'onboarding
  isBlockedWaitingForB2(): boolean {
    // Cette méthode sera utilisée côté frontend pour vérifier l'état
    // L'état réel sera récupéré via getOnboardingStatus()
    return false;
  }

  canAccessFullDashboard(): boolean {
    // Cette méthode sera utilisée côté frontend pour vérifier l'accès
    // L'état réel sera récupéré via checkDashboardAccess()
    return false;
  }
}
