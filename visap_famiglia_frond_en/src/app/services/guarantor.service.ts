import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export interface UpdateGuarantorProfileRequest {
  firstName?: string;
  lastName?: string;
  preferredLocale?: string;
}

export interface AssignedStudent {
  assignmentId: string;
  studentId: string;
  studentFirstName: string;
  studentLastName: string;
  studentEmail: string;
  status: string;
  assignedAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class GuarantorService {
  private apiUrl = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  /**
   * Récupère les étudiants assignés au garant connecté
   */
  getMyAssignedStudents(): Observable<AssignedStudent[]> {
    return this.http.get<AssignedStudent[]>(`${this.apiUrl}/guarant-assignments/my-students`, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Met à jour le statut d'une assignation
   */
  updateAssignmentStatus(assignmentId: number, status: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/guarant-assignments/${assignmentId}/status?status=${status}`, {}, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Met à jour le profil du garant connecté
   */
  updateProfile(profileData: UpdateGuarantorProfileRequest): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/guarant-assignments/profile`, profileData, {
      headers: this.authService.getAuthHeaders()
    });
  }

  /**
   * Supprime le profil garant (retire le rôle GARANT)
   */
  deleteProfile(): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/guarant-assignments/profile`, {
      headers: this.authService.getAuthHeaders()
    });
  }
}

