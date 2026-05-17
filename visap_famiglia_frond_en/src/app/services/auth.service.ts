import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, BehaviorSubject, tap, catchError, switchMap, map } from 'rxjs';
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
  relationshipToStudent: string;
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
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = environment.apiUrl;
  private currentUserSubject = new BehaviorSubject<UserDto | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    this.tryRestoreSession();
  }

  // Tente de récupérer le profil depuis l'API au démarrage.
  // N'envoie une requête que si des données sont en cache (session potentiellement active).
  // Sans cache → aucun appel, aucun 401 inutile dans la console.
  private tryRestoreSession(): void {
    const cached = localStorage.getItem('currentUser');
    if (!cached) return;

    try {
      this.currentUserSubject.next(JSON.parse(cached));
    } catch {
      localStorage.removeItem('currentUser');
      return;
    }

    // Rafraîchir depuis l'API pour valider que le cookie est encore valide
    this.getCurrentUser().subscribe({
      error: () => this.clearAuthData()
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
        this.router.navigate(['/login']);
      },
      error: () => {
        this.clearAuthData();
        this.router.navigate(['/login']);
      }
    });
  }

  softDeleteAccount(reason?: string): Observable<any> {
    return this.http.delete<any>(`${this.API_URL}/users/me`,
      { body: reason ? { reason } : {} }
    ).pipe(tap(() => this.clearAuthData()));
  }

  private clearAuthData(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
  }
}
