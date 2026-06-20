import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, BehaviorSubject, ReplaySubject, tap, catchError, switchMap, map } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  roles: string[];
}

export interface LanguageCertificateRequest {
  filename?: string;
  certificateType?: string;
  level?: string;
  score?: string;
}

export interface StudentRegisterRequest {
  email: string;
  password: string;
  confirmPassword: string;
  firstName: string;
  lastName: string;
  phone?: string;
  birthDate: string;
  birthCountry: string;
  visaDepositCountry: string;
  currentStudyLevel: string;
  preferredLanguage: string;
  languageCertificate: LanguageCertificateRequest;
}

export interface ParentRegisterRequest {
  email: string;
  password: string;
  confirmPassword: string;
  firstName: string;
  lastName: string;
  phone: string;
  relationshipWithStudent: string;
  studentEmail: string;
}

export interface GuarantorRegisterRequest {
  email: string;
  password: string;
  confirmPassword: string;
  firstName: string;
  lastName: string;
  phone: string;
  organization: string;
  position: string;
  experience: string;
}

export interface JwtResponse {
  token?: string;
}

export interface UserDto {
  id: string;
  email: string;
  roles: string[];
  firstName?: string;
  lastName?: string;
  phone?: string;
  preferredLocale?: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  // Champs ajoutés par le backend (record UserDto.java)
  premiumActive?: boolean;
  emailVerified?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = environment.apiUrl;
  private currentUserSubject = new BehaviorSubject<UserDto | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  /**
   * Émet `true` une seule fois quand la restauration de session est terminée
   * (succès ou échec). Les guards attendent ce signal avant de vérifier isAuthenticated().
   * ReplaySubject(1) pour que les souscripteurs tardifs reçoivent aussi la valeur.
   */
  private sessionReadySubject = new ReplaySubject<boolean>(1);
  public sessionReady$ = this.sessionReadySubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    this.tryRestoreSession();
  }

  // Tente de récupérer le profil depuis l'API au démarrage.
  // N'émet l'utilisateur qu'APRÈS validation du cookie JWT pour éviter
  // les erreurs 401/403 en cascade (SSE, notifications, etc.).
  private tryRestoreSession(): void {
    const cached = localStorage.getItem('currentUser');
    if (!cached) {
      // Pas de cache → session prête immédiatement (non connecté)
      this.sessionReadySubject.next(true);
      return;
    }

    try {
      JSON.parse(cached); // valider le JSON sans émettre
    } catch {
      localStorage.removeItem('currentUser');
      this.sessionReadySubject.next(true);
      return;
    }

    // Vérifier que le cookie JWT est encore valide — getCurrentUser() émet
    // via tap() uniquement en cas de succès → pas d'émission prématurée
    this.getCurrentUser().subscribe({
      next: () => this.sessionReadySubject.next(true),
      error: () => {
        this.clearAuthData();
        this.sessionReadySubject.next(true);
      }
    });
  }

  login(credentials: LoginRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/auth/login`, credentials)
      .pipe(switchMap(res => this.getCurrentUser().pipe(map(() => res))));
  }

  loginAgent(credentials: LoginRequest, secretCode: string): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/auth/login/agent`, {
      email: credentials.email,
      password: credentials.password,
      secretCode
    }).pipe(switchMap(res => this.getCurrentUser().pipe(map(() => res))));
  }

  /**
   * Vérifie si un email correspond à un compte agent.
   * Permet au formulaire de login d'afficher le champ "Code d'accès" dès la saisie de l'email.
   */
  checkRole(email: string): Observable<{ isAgent: boolean }> {
    return this.http.get<{ isAgent: boolean }>(`${this.API_URL}/auth/check-role`, {
      params: { email }
    });
  }

  /**
   * Vérifie si un email est déjà enregistré dans le système.
   * Utilisé par le formulaire d'inscription pour valider l'unicité en temps réel.
   */
  checkEmailExists(email: string): Observable<{ exists: boolean }> {
    return this.http.get<{ exists: boolean }>(`${this.API_URL}/auth/check-email`, {
      params: { email }
    });
  }

  registerStudent(studentData: StudentRegisterRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/auth/register/student`, studentData)
      .pipe(switchMap(res => this.getCurrentUser().pipe(map(() => res))));
  }

  registerParent(parentData: ParentRegisterRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/auth/register/parent`, parentData)
      .pipe(switchMap(res => this.getCurrentUser().pipe(map(() => res))));
  }

  registerGuarantor(guarantorData: GuarantorRegisterRequest): Observable<any> {
    return this.http.post<any>(`${this.API_URL}/auth/register/guarantor`, guarantorData);
  }

  register(userData: any): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/auth/register`, userData)
      .pipe(switchMap(res => this.getCurrentUser().pipe(map(() => res))));
  }

  getCurrentUser(): Observable<UserDto> {
    return this.http.get<UserDto>(`${this.API_URL}/auth/info-profile`)
      .pipe(
        tap(user => {
          this.currentUserSubject.next(user);
          localStorage.setItem('currentUser', JSON.stringify(user));
        }),
        catchError(error => {
          throw error;
        })
      );
  }

  getCurrentUserValue(): UserDto | null {
    return this.currentUserSubject.value;
  }

  refreshUser(): Observable<UserDto> {
    return this.getCurrentUser();
  }

  /**
   * Vérifie l'adresse email à partir du token reçu par mail.
   * Le backend renvoie 200 + message en cas de succès, 400 sinon.
   */
  verifyEmail(token: string): Observable<{ message: string }> {
    return this.http.get<{ message: string }>(`${this.API_URL}/auth/verify-email`, {
      params: { token }
    }).pipe(
      tap(() => {
        // Rafraîchir le profil pour mettre à jour emailVerified
        this.getCurrentUser().subscribe({ error: () => {} });
      })
    );
  }

  /**
   * Demande le renvoi du mail de vérification.
   * Anti-énumération : le backend retourne toujours 200 (succès silencieux).
   */
  resendVerification(email: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.API_URL}/auth/resend-verification`, { email });
  }

  /**
   * Indique si l'email de l'utilisateur connecté est vérifié.
   * Retourne true par défaut (compte ancien sans champ) pour éviter d'afficher
   * un bandeau intempestif sur les comptes pré-existant à cette feature.
   */
  isEmailVerified(): boolean {
    const user = this.currentUserSubject.value;
    if (!user) return true;
    // null/undefined → considéré vérifié (rétrocompatibilité). Seul `false` explicite affiche le bandeau.
    return user.emailVerified !== false;
  }

  // Conservé pour compatibilité — retourne des headers vides (le cookie est envoyé automatiquement)
  getAuthHeaders(): HttpHeaders {
    return new HttpHeaders();
  }

  isAuthenticated(): boolean {
    return this.currentUserSubject.value !== null;
  }

  hasRole(role: string): boolean {
    const user = this.currentUserSubject.value;
    return user ? user.roles.includes(role) : false;
  }

  isStudent(): boolean {
    const user = this.currentUserSubject.value;
    if (!user?.roles) return false;
    return user.roles.some(r => r === 'ROLE_ETUDIANT' || r === 'ETUDIANT');
  }

  isParent(): boolean {
    const user = this.currentUserSubject.value;
    if (!user?.roles) return false;
    return user.roles.some(r => r === 'ROLE_PARENT' || r === 'PARENT');
  }

  isGuarantor(): boolean {
    const user = this.currentUserSubject.value;
    if (!user?.roles) return false;
    return user.roles.some(r => r === 'ROLE_GARANT' || r === 'GARANT');
  }

  isAdmin(): boolean {
    const user = this.currentUserSubject.value;
    if (!user?.roles) return false;
    return user.roles.some(r => r === 'ROLE_ADMIN' || r === 'ADMIN');
  }

  isAgent(): boolean {
    const user = this.currentUserSubject.value;
    if (!user?.roles) return false;
    return user.roles.some(r => r === 'ROLE_AGENT' || r === 'AGENT');
  }

  logout(): void {
    this.http.post(`${this.API_URL}/auth/logout`, {}).subscribe({
      complete: () => {
        this.clearAuthData();
        this.router.navigate(['/']);
      },
      error: () => {
        this.clearAuthData();
        this.router.navigate(['/']);
      }
    });
  }

  /**
   * Change le mot de passe de l'utilisateur connecté.
   * Nécessite le mot de passe actuel pour confirmation.
   */
  changePassword(currentPassword: string, newPassword: string): Observable<any> {
    return this.http.put<any>(`${this.API_URL}/users/me/password`, {
      currentPassword,
      newPassword
    });
  }

  /**
   * Suppression logique du compte avec confirmation par mot de passe.
   * Le password est requis pour les nouvelles intégrations ; pour la rétrocompatibilité
   * il reste optionnel (le backend acceptera mais loggera un warning).
   */
  softDeleteAccount(reasonOrPassword?: string, reason?: string): Observable<any> {
    // Surcharge : ancienne signature softDeleteAccount(reason) → 1 seul argument
    // Nouvelle signature : softDeleteAccount(password, reason)
    let body: { reason?: string; password?: string } = {};
    if (reasonOrPassword !== undefined && reason !== undefined) {
      // Nouveau format : (password, reason)
      body = { password: reasonOrPassword, reason };
    } else if (reasonOrPassword !== undefined) {
      // Ancien format : (reason) — pas de password
      body = { reason: reasonOrPassword };
    }
    return this.http.delete<any>(`${this.API_URL}/users/me`,
      { body }
    ).pipe(tap(() => this.clearAuthData()));
  }

  private clearAuthData(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
  }
}
