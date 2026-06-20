import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

export interface StudentProfile {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  birthDate: string;
  birthCountry: string;
  visaSubmissionCountry: string;
  minor: boolean;
  currentStudyLevel: string;
  preferredLanguage: string;
  languageLevel: string;
  phone: string;
  address: string;
  city: string;
  countryOfResidence: string;
  
  // Propriétés du certificat B2
  b2CertificateProvided: boolean;
  b2CertificateValidated: boolean;
  b2CertificateType?: string;
  b2CertificateScore?: string;
  b2CertificateFilename?: string;
  b2CertificateSubmittedAt?: string;
  b2CertificateValidatedAt?: string;
}

export interface MinorStatusResponse {
  isMinor: boolean;
  message: string;
  recommendation: string;
  requiresAgentContact: boolean;
}

export interface WelcomeMessage {
  welcomeText: string;
  firstName: string;
  animation: string;
  parentInvitation: string;
  language: string;
  isMinor: boolean;
}

export interface StudentDashboard {
  profile: StudentProfile;
  minorStatus: MinorStatusResponse;
  welcomeMessage: WelcomeMessage;
}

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
}

export interface DashboardAccess {
  canAccess: boolean;
  isBlocked: boolean;
  message: string;
  actionRequired: string;
  nextStep: string;
}

export interface DashboardData {
  welcomeMessage: string;
  userInfo: {
    name: string;
    email: string;
  };
  features: {
    dossierVisa: boolean;
    notifications: boolean;
    profil: boolean;
  };
  onboardingStatus: string;
}

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  private readonly API_URL = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  /**
   * Récupère le profil de l'étudiant connecté
   */
  getProfile(): Observable<StudentProfile> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<StudentProfile>(`${this.API_URL}/students/profile`, { headers });
  }

  /**
   * Vérifie le statut mineur de l'étudiant
   */
  checkMinorStatus(): Observable<MinorStatusResponse> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<MinorStatusResponse>(`${this.API_URL}/students/minor-status`, { headers });
  }

  /**
   * Récupère le message d'accueil personnalisé
   */
  getWelcomeMessage(): Observable<WelcomeMessage> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<WelcomeMessage>(`${this.API_URL}/students/welcome`, { headers });
  }

  /**
   * Récupère le message d'accueil pour mineur
   */
  getMinorWelcomeMessage(): Observable<WelcomeMessage> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<WelcomeMessage>(`${this.API_URL}/students/welcome/minor`, { headers });
  }

  /**
   * Récupère le dashboard complet de l'étudiant
   */
  getDashboard(): Observable<StudentDashboard> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<StudentDashboard>(`${this.API_URL}/students/dashboard`, { headers });
  }

  /**
   * Met à jour le profil de l'étudiant
   */
  updateProfile(profileData: Partial<StudentProfile>): Observable<StudentProfile> {
    const headers = this.authService.getAuthHeaders();
    return this.http.patch<StudentProfile>(`${this.API_URL}/students/profile`, profileData, { headers });
  }

  /**
   * Supprime le profil de l'étudiant
   */
  deleteProfile(): Observable<void> {
    const headers = this.authService.getAuthHeaders();
    return this.http.delete<void>(`${this.API_URL}/students/profile`, { headers });
  }

  /**
   * Récupère le statut d'onboarding de l'étudiant
   */
  getOnboardingStatus(): Observable<OnboardingStatus> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<OnboardingStatus>(`${this.API_URL}/student/onboarding/status`, { headers });
  }

  /**
   * Vérifie l'accès au dashboard
   */
  checkDashboardAccess(): Observable<DashboardAccess> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DashboardAccess>(`${this.API_URL}/student/dashboard/access-check`, { headers });
  }

  /**
   * Récupère les données du dashboard
   */
  getDashboardData(): Observable<DashboardData> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<DashboardData>(`${this.API_URL}/student/dashboard/data`, { headers });
  }

  /**
   * Récupère les informations de redirection d'onboarding
   */
  getOnboardingRedirect(): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<any>(`${this.API_URL}/student/dashboard/redirect`, { headers });
  }

  /**
   * Vérifie le statut d'activation de la messagerie
   */
  getMessagingStatus(): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.get<any>(`${this.API_URL}/students/messaging-status`, { headers });
  }

  /**
   * Active la messagerie avec un code d'activation
   */
  activateMessaging(activationCode: string): Observable<any> {
    const headers = this.authService.getAuthHeaders();
    return this.http.post<any>(`${this.API_URL}/students/messaging-activate`, 
      { activationCode }, 
      { headers });
  }

  /**
   * Récupère tous les types d'institutions actifs (structures)
   */
  getInstitutionTypes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/reference/institution-types`);
  }
}