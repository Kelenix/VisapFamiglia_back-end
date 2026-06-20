import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

// Anciennes interfaces pour la compatibilité
export interface OnboardingStats {
  totalStudents: number;
  completedOnboarding: number;
  pendingB2Validation: number;
  blockedStudents: number;
}

export interface DossierInfo {
  id: string;
  dossierNumber: string;
  dossierStatus: string;
  studentName: string;
  studentEmail: string;
  createdAt: string;
  updatedAt: string;
  owner: {
    firstName: string;
    lastName: string;
    email: string;
  };
  visaCountry: string;
  submittedAt?: string;
}

export interface StudentInfo {
  userId: string;
  firstName: string;
  lastName: string;
  email: string;
  status: string;
  createdAt: string;
  stepDescription?: string;
  b2CertificateType?: string;
  b2CertificateScore?: string;
  b2CertificateFilename?: string;
  b2CertificateProvided?: boolean;
  b2CertificateValidated?: boolean;
  submittedAt?: string;
  messagingActivated?: boolean;
  phone?: string;
  deleted?: boolean; // compte supprimé par l'étudiant (soft delete)
  premiumActive?: boolean; // statut premium activé par l'admin
}

export interface AgentCreationRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
}

export interface AgentCreationResponse {
  userId: string;
  email: string;
  firstName: string;
  lastName: string;
  secretCode: string;
  message: string;
}

export interface AdminCreationRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
}

export interface AdminCreationResponse {
  userId: string;
  email: string;
  firstName: string;
  lastName: string;
  message: string;
}

// Nouvelles interfaces pour les statistiques globales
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
export class AdminService {
  private apiUrl = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient, private authService: AuthService) {}

  // Anciennes méthodes pour la compatibilité
  getOnboardingStats(): Observable<OnboardingStats> {
    return this.http.get<OnboardingStats>(`${this.apiUrl}/onboarding-stats`);
  }

  getAllDossiers(): Observable<DossierInfo[]> {
    return this.http.get<DossierInfo[]>(`${this.apiUrl}/dossiers`, { headers: this.authService.getAuthHeaders() });
  }

  getDossierById(id: string): Observable<DossierInfo> {
    return this.http.get<DossierInfo>(`${this.apiUrl}/dossiers/${id}`, { headers: this.authService.getAuthHeaders() });
  }

  getAllStudents(search?: string): Observable<StudentInfo[]> {
    // Recherche serveur optionnelle : si 'search' fourni, filtre côté backend
    const url = search && search.trim()
      ? `${this.apiUrl}/students/onboarding?search=${encodeURIComponent(search.trim())}`
      : `${this.apiUrl}/students/onboarding`;
    return this.http.get<StudentInfo[]>(url, { headers: this.authService.getAuthHeaders() });
  }

  getStudentDetails(userId: string): Observable<StudentInfo> {
    console.log('=== DEBUG: AdminService.getStudentDetails ===');
    console.log('userId:', userId);
    console.log('URL:', `${environment.apiUrl}/student/onboarding/admin/students/${userId}`);
    console.log('Headers:', this.authService.getAuthHeaders());
    console.log('==========================================');
    
    return this.http.get<any>(`${environment.apiUrl}/student/onboarding/admin/students/${userId}`, { headers: this.authService.getAuthHeaders() }).pipe(
      map((data: any) => {
        console.log('=== DEBUG: Raw student data from API ===');
        console.log('data:', data);
        console.log('data.userId:', data.userId);
        console.log('data.b2CertificateFilename:', data.b2CertificateFilename);
        console.log('=====================================');
        
        const mappedUser: StudentInfo = {
          userId: data.userId,
          firstName: data.firstName,
          lastName: data.lastName,
          email: data.email,
          status: 'ACTIVE',
          createdAt: data.createdAt,
          stepDescription: data.stepDescription || 'Étudiant en cours d\'onboarding',
          b2CertificateType: data.b2CertificateType || 'Non spécifié',
          b2CertificateScore: data.b2CertificateScore || 'Non spécifié',
          b2CertificateFilename: data.b2CertificateFilename || undefined,
          b2CertificateProvided: data.b2CertificateProvided || false,
          b2CertificateValidated: data.b2CertificateValidated || false,
          submittedAt: data.submittedAt || data.createdAt
        };
        
        console.log('=== DEBUG: Mapped user data ===');
        console.log('mappedUser:', mappedUser);
        console.log('mappedUser.b2CertificateFilename:', mappedUser.b2CertificateFilename);
        console.log('================================');
        
        return mappedUser;
      })
    );
  }

  approveDossier(dossierId: string): Observable<any> {
    return this.http.post(`${environment.apiUrl}/dossiers/${dossierId}/approve`, {}, {
      headers: this.authService.getAuthHeaders()
    });
  }

  rejectDossier(dossierId: string, reason: string): Observable<any> {
    return this.http.post(`${environment.apiUrl}/dossiers/${dossierId}/reject`, { reason }, {
      headers: this.authService.getAuthHeaders()
    });
  }

  reviewDossier(dossierId: string): Observable<any> {
    return this.http.post(`${environment.apiUrl}/dossiers/${dossierId}/review`, {}, {
      headers: this.authService.getAuthHeaders()
    });
  }

  deleteDossier(dossierId: string): Observable<any> {
    return this.http.delete(`${environment.apiUrl}/dossiers/${dossierId}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  validateB2Certificate(userId: string, notes: string): Observable<any> {
    return this.http.post(`${environment.apiUrl}/student/onboarding/validate-b2-certificate/${userId}`, { notes }, {
      headers: this.authService.getAuthHeaders()
    });
  }

  rejectB2Certificate(userId: string, reason: string): Observable<any> {
    return this.http.post(`${environment.apiUrl}/student/onboarding/admin/reject-b2-certificate/${userId}`, { notes: reason }, {
      headers: this.authService.getAuthHeaders()
    });
  }

  downloadB2Certificate(userId: string): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/student/onboarding/admin/download-b2-certificate/${userId}`, {
      headers: this.authService.getAuthHeaders(),
      responseType: 'blob'
    });
  }

  isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  // Nouvelles méthodes pour les statistiques globales
  getGlobalStatistics(): Observable<GlobalStatistics> {
    return this.http.get<GlobalStatistics>(`${this.apiUrl}/statistics`, { headers: this.authService.getAuthHeaders() });
  }

  getDossierStatistics(): Observable<DossierStatistics> {
    return this.http.get<DossierStatistics>(`${this.apiUrl}/statistics/dossiers`, { headers: this.authService.getAuthHeaders() });
  }

  getUserStatistics(): Observable<UserStatistics> {
    return this.http.get<UserStatistics>(`${this.apiUrl}/statistics/users`, { headers: this.authService.getAuthHeaders() });
  }

  /**
   * Crée un nouveau compte agent avec un code secret généré automatiquement
   */
  createAgent(agentData: AgentCreationRequest): Observable<AgentCreationResponse> {
    return this.http.post<AgentCreationResponse>(`${this.apiUrl}/agents`, agentData, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Crée un nouveau compte administrateur
   */
  createAdmin(adminData: AdminCreationRequest): Observable<AdminCreationResponse> {
    return this.http.post<AdminCreationResponse>(`${this.apiUrl}/admins`, adminData, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Teste l'accès admin et retourne les informations de l'utilisateur connecté
   */
  getUserInfo(): Observable<any> {
    return this.http.get(`${this.apiUrl}/user-info`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère tous les étudiants (pour la messagerie)
   */
  getAllStudentsAsUsers(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/students`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère tous les agents
   */
  getAllAgents(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/agents`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère tous les administrateurs
   */
  getAllAdmins(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/admins`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Crée un nouveau type d'institution avec une image
   */
  createInstitutionType(institutionTypeData: any, imageFile: File | null): Observable<any> {
    const formData = new FormData();
    formData.append('code', institutionTypeData.code);
    formData.append('name', institutionTypeData.name);
    if (institutionTypeData.description) {
      formData.append('description', institutionTypeData.description);
    }
    if (institutionTypeData.websiteUrl) {
      formData.append('websiteUrl', institutionTypeData.websiteUrl);
    }
    if (institutionTypeData.displayOrder !== undefined && institutionTypeData.displayOrder !== null) {
      formData.append('displayOrder', institutionTypeData.displayOrder.toString());
    }
    if (imageFile) {
      formData.append('image', imageFile);
    }

    // Le navigateur définit automatiquement Content-Type avec le boundary pour FormData.
    // Le cookie httpOnly est envoyé automatiquement via withCredentials (intercepteur).
    return this.http.post<any>(`${environment.apiUrl}/admin/institution-types`, formData);
  }

  /**
   * Récupère tous les types d'institutions
   */
  getAllInstitutionTypes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/institution-types`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère les types d'institutions actifs
   */
  getActiveInstitutionTypes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/institution-types/active`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère un type d'institution par son ID
   */
  getInstitutionTypeById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/institution-types/${id}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Met à jour un type d'institution avec une image optionnelle
   */
  updateInstitutionType(id: number, institutionTypeData: any, imageFile: File | null): Observable<any> {
    const formData = new FormData();
    if (institutionTypeData.code) {
      formData.append('code', institutionTypeData.code);
    }
    if (institutionTypeData.name) {
      formData.append('name', institutionTypeData.name);
    }
    if (institutionTypeData.description) {
      formData.append('description', institutionTypeData.description);
    }
    if (institutionTypeData.websiteUrl) {
      formData.append('websiteUrl', institutionTypeData.websiteUrl);
    }
    if (institutionTypeData.displayOrder !== undefined && institutionTypeData.displayOrder !== null) {
      formData.append('displayOrder', institutionTypeData.displayOrder.toString());
    }
    if (institutionTypeData.active !== undefined && institutionTypeData.active !== null) {
      formData.append('active', institutionTypeData.active.toString());
    }
    if (imageFile) {
      formData.append('image', imageFile);
    }

    return this.http.put<any>(`${environment.apiUrl}/admin/institution-types/${id}`, formData);
  }

  /**
   * Supprime un type d'institution
   */
  deleteInstitutionType(id: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/institution-types/${id}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère les détails d'un agent
   */
  getAgentDetails(agentId: string): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/agents/${agentId}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Met à jour un agent
   */
  updateAgent(agentId: string, updateData: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/agents/${agentId}`, updateData, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Supprime un agent
   */
  deleteAgent(agentId: string): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/agents/${agentId}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Génère un code d'activation pour la messagerie d'un étudiant
   */
  generateMessagingActivationCode(studentId: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/students/${studentId}/messaging-code`, {}, {
      headers: this.authService.getAuthHeaders()
    });
  }

  getExistingMessagingCode(studentId: string): Observable<{ hasCode: boolean; activationCode?: string; used?: boolean; createdAt?: string; usedAt?: string }> {
    return this.http.get<any>(`${this.apiUrl}/students/${studentId}/messaging-code`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Récupère tous les parents
   */
  getAllParents(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/parents`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère les détails d'un parent
   */
  getParentDetails(parentId: string): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/parents/${parentId}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Crée un nouveau parent
   */
  createParent(parentData: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/parents`, parentData, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Met à jour un parent
   */
  updateParent(parentId: string, updateData: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/parents/${parentId}`, updateData, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Supprime un parent
   */
  deleteParent(parentId: string): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/parents/${parentId}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère tous les garants
   */
  getAllGuarantors(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/guarantors`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère les garants en attente d'activation
   */
  getPendingGuarantors(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/guarantors/pending`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Active un compte garant
   */
  activateGuarantor(guarantorId: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/guarantors/${guarantorId}/activate`, {}, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Assigne un étudiant à un garant
   */
  assignStudentToGuarantor(assignmentData: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/guarantors/assign-student`, assignmentData, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère toutes les assignations garant-étudiant
   */
  getGuarantorAssignments(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/guarantors/assignments`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère le garant assigné à l'étudiant connecté
   */
  getMyAssignedGuarantor(): Observable<any> {
    return this.http.get<any>(`${environment.apiUrl}/guarant-assignments/my-guarantor`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Récupère les étudiants assignés au garant connecté
   */
  getMyAssignedStudents(): Observable<any[]> {
    return this.http.get<any[]>(`${environment.apiUrl}/guarant-assignments/my-students`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }

  /**
   * Supprime un garant
   */
  deleteGuarantor(guarantorId: string): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/guarantors/${guarantorId}`, { 
      headers: this.authService.getAuthHeaders() 
    });
  }
}